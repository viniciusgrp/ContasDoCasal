-- Parcelamentos no cartão e radar de assinaturas do Lume.
-- Incremental: não altera migrations anteriores nem objetos de outros apps.
-- Membros da família vivem em lume_household_members (não existe lume_family_members).

ALTER TABLE public.lume_transactions
    ADD COLUMN IF NOT EXISTS installments_count INTEGER NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS installment_group_id UUID;

UPDATE public.lume_transactions
SET installments_count = installment_total
WHERE installment_total IS NOT NULL
  AND installment_total BETWEEN 2 AND 24
  AND installments_count = 1;

ALTER TABLE public.lume_transactions
    DROP CONSTRAINT IF EXISTS lume_transactions_installments_count_check;

ALTER TABLE public.lume_transactions
    ADD CONSTRAINT lume_transactions_installments_count_check
    CHECK (installments_count >= 1 AND installments_count <= 24);

CREATE INDEX IF NOT EXISTS idx_lume_transactions_installment_group
    ON public.lume_transactions(installment_group_id);

COMMENT ON COLUMN public.lume_transactions.installments_count IS 'Quantidade de parcelas. 1 = à vista.';
COMMENT ON COLUMN public.lume_transactions.installment_group_id IS 'Agrupa as parcelas da mesma compra.';

CREATE TABLE IF NOT EXISTS public.lume_subscriptions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES public.lume_profiles(id) ON DELETE CASCADE,
    household_id UUID REFERENCES public.lume_households(id) ON DELETE SET NULL,
    scope TEXT NOT NULL DEFAULT 'personal' CHECK (scope IN ('personal', 'family')),
    name TEXT NOT NULL,
    merchant TEXT NOT NULL,
    billing_day INTEGER NOT NULL CHECK (billing_day BETWEEN 1 AND 31),
    current_amount NUMERIC(15, 2) NOT NULL CHECK (current_amount >= 0),
    previous_amount NUMERIC(15, 2),
    category_name TEXT NOT NULL DEFAULT '',
    subcategory_name TEXT NOT NULL DEFAULT '',
    status TEXT NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'paused')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_lume_subscriptions_user
    ON public.lume_subscriptions(user_id);
CREATE INDEX IF NOT EXISTS idx_lume_subscriptions_household
    ON public.lume_subscriptions(household_id);

ALTER TABLE public.lume_subscriptions ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users select own or family subscriptions" ON public.lume_subscriptions;
CREATE POLICY "Users select own or family subscriptions"
    ON public.lume_subscriptions
    FOR SELECT
    TO authenticated
    USING (
        user_id = (SELECT auth.uid())
        OR (
            scope = 'family'
            AND household_id IS NOT NULL
            AND EXISTS (
                SELECT 1 FROM public.lume_household_members AS hm
                WHERE hm.household_id = lume_subscriptions.household_id
                  AND hm.user_id = (SELECT auth.uid())
            )
        )
    );

DROP POLICY IF EXISTS "Users insert own or family subscriptions" ON public.lume_subscriptions;
CREATE POLICY "Users insert own or family subscriptions"
    ON public.lume_subscriptions
    FOR INSERT
    TO authenticated
    WITH CHECK (
        user_id = (SELECT auth.uid())
        AND (
            scope = 'personal'
            OR (
                scope = 'family'
                AND household_id IS NOT NULL
                AND EXISTS (
                    SELECT 1 FROM public.lume_household_members AS hm
                    WHERE hm.household_id = lume_subscriptions.household_id
                      AND hm.user_id = (SELECT auth.uid())
                )
            )
        )
    );

DROP POLICY IF EXISTS "Users update own or family subscriptions" ON public.lume_subscriptions;
CREATE POLICY "Users update own or family subscriptions"
    ON public.lume_subscriptions
    FOR UPDATE
    TO authenticated
    USING (
        user_id = (SELECT auth.uid())
        OR (
            scope = 'family'
            AND household_id IS NOT NULL
            AND EXISTS (
                SELECT 1 FROM public.lume_household_members AS hm
                WHERE hm.household_id = lume_subscriptions.household_id
                  AND hm.user_id = (SELECT auth.uid())
            )
        )
    )
    WITH CHECK (
        user_id = (SELECT auth.uid())
        OR (
            scope = 'family'
            AND household_id IS NOT NULL
            AND EXISTS (
                SELECT 1 FROM public.lume_household_members AS hm
                WHERE hm.household_id = lume_subscriptions.household_id
                  AND hm.user_id = (SELECT auth.uid())
            )
        )
    );

DROP POLICY IF EXISTS "Users delete own or family subscriptions" ON public.lume_subscriptions;
CREATE POLICY "Users delete own or family subscriptions"
    ON public.lume_subscriptions
    FOR DELETE
    TO authenticated
    USING (
        user_id = (SELECT auth.uid())
        OR (
            scope = 'family'
            AND household_id IS NOT NULL
            AND EXISTS (
                SELECT 1 FROM public.lume_household_members AS hm
                WHERE hm.household_id = lume_subscriptions.household_id
                  AND hm.user_id = (SELECT auth.uid())
            )
        )
    );

DROP TRIGGER IF EXISTS update_lume_subscriptions_updated_at ON public.lume_subscriptions;
CREATE TRIGGER update_lume_subscriptions_updated_at
    BEFORE UPDATE ON public.lume_subscriptions
    FOR EACH ROW EXECUTE FUNCTION lume_update_updated_at_column();

COMMENT ON TABLE public.lume_subscriptions IS 'Assinaturas recorrentes do Lume, com escopo pessoal ou família';
