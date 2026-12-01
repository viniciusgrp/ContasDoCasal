-- Pix no perfil do Lume e regras locais de notificação bancária.
-- Prefixo lume_ para conviver com o Tá Feito no mesmo projeto.

ALTER TABLE public.lume_profiles
    ADD COLUMN IF NOT EXISTS pix_key TEXT,
    ADD COLUMN IF NOT EXISTS pix_merchant_name TEXT,
    ADD COLUMN IF NOT EXISTS pix_city TEXT;

CREATE TABLE IF NOT EXISTS public.lume_notification_rules (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES public.lume_profiles(id) ON DELETE CASCADE,
    merchant_contains TEXT NOT NULL,
    category_name TEXT NOT NULL,
    subcategory_name TEXT NOT NULL,
    auto_approve BOOLEAN NOT NULL DEFAULT FALSE,
    split_with_family BOOLEAN NOT NULL DEFAULT FALSE,
    split_type TEXT,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

ALTER TABLE public.lume_notification_rules ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users select own notification rules"
    ON public.lume_notification_rules
    FOR SELECT
    TO authenticated
    USING (user_id = (SELECT auth.uid()));

CREATE POLICY "Users insert own notification rules"
    ON public.lume_notification_rules
    FOR INSERT
    TO authenticated
    WITH CHECK (user_id = (SELECT auth.uid()));

CREATE POLICY "Users update own notification rules"
    ON public.lume_notification_rules
    FOR UPDATE
    TO authenticated
    USING (user_id = (SELECT auth.uid()))
    WITH CHECK (user_id = (SELECT auth.uid()));

CREATE POLICY "Users delete own notification rules"
    ON public.lume_notification_rules
    FOR DELETE
    TO authenticated
    USING (user_id = (SELECT auth.uid()));

DROP TRIGGER IF EXISTS update_lume_notification_rules_updated_at ON public.lume_notification_rules;
CREATE TRIGGER update_lume_notification_rules_updated_at
    BEFORE UPDATE ON public.lume_notification_rules
    FOR EACH ROW EXECUTE FUNCTION lume_update_updated_at_column();

COMMENT ON TABLE public.lume_notification_rules IS 'Regras de auto-lançamento a partir de notificações bancárias do Lume';
