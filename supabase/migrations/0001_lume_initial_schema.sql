-- ====================================================================
-- Lume - Schema Inicial (Fase 1)
-- ====================================================================
-- Todas as tabelas usam o prefixo "lume_" para coexistir com outros
-- apps no mesmo projeto Supabase (compartilhado com "Não Procrastinar")
--
-- Este schema implementa:
-- - Perfis de usuário
-- - Preferências e customização
-- - Gestão familiar (households) com convites seguros
-- - Contas e cartões
-- - Categorias hierárquicas
-- - Transações e divisões
-- - Acertos entre o casal
-- - Cofrinhos
-- - Lembretes
--
-- Todas as tabelas têm RLS habilitado usando boas práticas atuais do Supabase
-- ====================================================================

-- Habilitar extensões necessárias
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ====================================================================
-- PERFIS DE USUÁRIO
-- ====================================================================

CREATE TABLE lume_profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    display_name TEXT,
    avatar_url TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- RLS para lume_profiles
ALTER TABLE lume_profiles ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view their own profile"
    ON lume_profiles FOR SELECT
    TO authenticated
    USING (id = (SELECT auth.uid()));

CREATE POLICY "Users can insert their own profile"
    ON lume_profiles FOR INSERT
    TO authenticated
    WITH CHECK (id = (SELECT auth.uid()));

CREATE POLICY "Users can update their own profile"
    ON lume_profiles FOR UPDATE
    TO authenticated
    USING (id = (SELECT auth.uid()))
    WITH CHECK (id = (SELECT auth.uid()));

-- ====================================================================
-- PREFERÊNCIAS DO USUÁRIO
-- ====================================================================

CREATE TYPE lume_theme_mode AS ENUM ('system', 'light', 'dark');
CREATE TYPE lume_accent_color AS ENUM ('blue', 'purple', 'green', 'orange', 'pink', 'teal');
CREATE TYPE lume_home_module AS ENUM ('summary', 'couple_settlement', 'cards', 'piggy_banks', 'reminders', 'notification_capture');

CREATE TABLE lume_user_preferences (
    user_id UUID PRIMARY KEY REFERENCES lume_profiles(id) ON DELETE CASCADE,
    theme_mode lume_theme_mode DEFAULT 'system',
    accent_color lume_accent_color DEFAULT 'blue',
    family_mode_enabled BOOLEAN DEFAULT FALSE,
    visible_home_modules lume_home_module[] DEFAULT ARRAY['summary', 'couple_settlement', 'cards', 'piggy_banks', 'reminders']::lume_home_module[],
    currency_code TEXT DEFAULT 'BRL',
    closing_day INTEGER DEFAULT 1 CHECK (closing_day BETWEEN 1 AND 28),
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- RLS para lume_user_preferences
ALTER TABLE lume_user_preferences ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view their own preferences"
    ON lume_user_preferences FOR SELECT
    TO authenticated
    USING (user_id = (SELECT auth.uid()));

CREATE POLICY "Users can insert their own preferences"
    ON lume_user_preferences FOR INSERT
    TO authenticated
    WITH CHECK (user_id = (SELECT auth.uid()));

CREATE POLICY "Users can update their own preferences"
    ON lume_user_preferences FOR UPDATE
    TO authenticated
    USING (user_id = (SELECT auth.uid()))
    WITH CHECK (user_id = (SELECT auth.uid()));

-- ====================================================================
-- GRUPOS FAMILIARES (HOUSEHOLDS)
-- ====================================================================

CREATE TABLE lume_households (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name TEXT NOT NULL,
    created_by UUID NOT NULL REFERENCES lume_profiles(id) ON DELETE RESTRICT,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- RLS para lume_households
ALTER TABLE lume_households ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view households they belong to"
    ON lume_households FOR SELECT
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM lume_household_members
            WHERE household_id = lume_households.id
            AND user_id = (SELECT auth.uid())
        )
    );

CREATE POLICY "Users can create households"
    ON lume_households FOR INSERT
    TO authenticated
    WITH CHECK (created_by = (SELECT auth.uid()));

CREATE POLICY "Household creators can update their household"
    ON lume_households FOR UPDATE
    TO authenticated
    USING (created_by = (SELECT auth.uid()))
    WITH CHECK (created_by = (SELECT auth.uid()));

-- ====================================================================
-- MEMBROS DO GRUPO FAMILIAR
-- ====================================================================

CREATE TYPE lume_household_role AS ENUM ('owner', 'member');

CREATE TABLE lume_household_members (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    household_id UUID NOT NULL REFERENCES lume_households(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES lume_profiles(id) ON DELETE CASCADE,
    role lume_household_role DEFAULT 'member',
    monthly_income DECIMAL(15, 2) DEFAULT 0,
    joined_at TIMESTAMPTZ DEFAULT NOW(),
    UNIQUE (household_id, user_id)
);

-- RLS para lume_household_members
ALTER TABLE lume_household_members ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view members of their households"
    ON lume_household_members FOR SELECT
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM lume_household_members AS hm
            WHERE hm.household_id = lume_household_members.household_id
            AND hm.user_id = (SELECT auth.uid())
        )
    );

CREATE POLICY "Users can insert themselves as members via invite function"
    ON lume_household_members FOR INSERT
    TO authenticated
    WITH CHECK (user_id = (SELECT auth.uid()));

CREATE POLICY "Members can update their own membership"
    ON lume_household_members FOR UPDATE
    TO authenticated
    USING (user_id = (SELECT auth.uid()))
    WITH CHECK (user_id = (SELECT auth.uid()));

CREATE POLICY "Owners can update member roles and income"
    ON lume_household_members FOR UPDATE
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM lume_household_members AS hm
            WHERE hm.household_id = lume_household_members.household_id
            AND hm.user_id = (SELECT auth.uid())
            AND hm.role = 'owner'
        )
    )
    WITH CHECK (
        EXISTS (
            SELECT 1 FROM lume_household_members AS hm
            WHERE hm.household_id = lume_household_members.household_id
            AND hm.user_id = (SELECT auth.uid())
            AND hm.role = 'owner'
        )
    );

-- ====================================================================
-- CONVITES PARA GRUPO FAMILIAR
-- ====================================================================

CREATE TABLE lume_household_invites (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    household_id UUID NOT NULL REFERENCES lume_households(id) ON DELETE CASCADE,
    invite_code TEXT NOT NULL UNIQUE,
    invite_token TEXT NOT NULL UNIQUE,
    created_by UUID NOT NULL REFERENCES lume_profiles(id) ON DELETE CASCADE,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    used_at TIMESTAMPTZ,
    used_by UUID REFERENCES lume_profiles(id) ON DELETE SET NULL
);

-- Índices para busca rápida
CREATE INDEX idx_lume_household_invites_code ON lume_household_invites(invite_code);
CREATE INDEX idx_lume_household_invites_token ON lume_household_invites(invite_token);

-- RLS para lume_household_invites
ALTER TABLE lume_household_invites ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view invites from their households"
    ON lume_household_invites FOR SELECT
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM lume_household_members
            WHERE household_id = lume_household_invites.household_id
            AND user_id = (SELECT auth.uid())
        )
    );

CREATE POLICY "Household members can create invites"
    ON lume_household_invites FOR INSERT
    TO authenticated
    WITH CHECK (
        created_by = (SELECT auth.uid())
        AND EXISTS (
            SELECT 1 FROM lume_household_members
            WHERE household_id = lume_household_invites.household_id
            AND user_id = (SELECT auth.uid())
        )
    );

-- Função para gerar código curto de convite (6 caracteres alfanuméricos)
CREATE OR REPLACE FUNCTION lume_generate_invite_code()
RETURNS TEXT AS $$
DECLARE
    chars TEXT := 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
    result TEXT := '';
    i INTEGER;
BEGIN
    FOR i IN 1..6 LOOP
        result := result || substr(chars, floor(random() * length(chars) + 1)::INTEGER, 1);
    END LOOP;
    RETURN result;
END;
$$ LANGUAGE plpgsql VOLATILE;

-- Função segura para entrar em um grupo familiar via código ou token
CREATE OR REPLACE FUNCTION lume_join_household_via_invite(
    p_invite_code TEXT DEFAULT NULL,
    p_invite_token TEXT DEFAULT NULL
)
RETURNS JSON AS $$
DECLARE
    v_invite RECORD;
    v_household_id UUID;
    v_user_id UUID;
    v_result JSON;
BEGIN
    -- Obter user_id atual
    v_user_id := auth.uid();
    
    IF v_user_id IS NULL THEN
        RETURN json_build_object('success', FALSE, 'error', 'Not authenticated');
    END IF;

    -- Buscar convite válido
    SELECT * INTO v_invite
    FROM lume_household_invites
    WHERE (
        (p_invite_code IS NOT NULL AND invite_code = p_invite_code)
        OR (p_invite_token IS NOT NULL AND invite_token = p_invite_token)
    )
    AND used_at IS NULL
    AND expires_at > NOW();

    IF NOT FOUND THEN
        RETURN json_build_object('success', FALSE, 'error', 'Invalid or expired invite');
    END IF;

    v_household_id := v_invite.household_id;

    -- Verificar se já é membro
    IF EXISTS (
        SELECT 1 FROM lume_household_members
        WHERE household_id = v_household_id
        AND user_id = v_user_id
    ) THEN
        RETURN json_build_object('success', FALSE, 'error', 'Already a member');
    END IF;

    -- Adicionar como membro
    INSERT INTO lume_household_members (household_id, user_id, role)
    VALUES (v_household_id, v_user_id, 'member');

    -- Marcar convite como usado
    UPDATE lume_household_invites
    SET used_at = NOW(), used_by = v_user_id
    WHERE id = v_invite.id;

    RETURN json_build_object(
        'success', TRUE,
        'household_id', v_household_id,
        'message', 'Successfully joined household'
    );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- ====================================================================
-- CONTAS E CARTÕES
-- ====================================================================

CREATE TYPE lume_account_type AS ENUM ('checking', 'savings', 'credit_card', 'meal_voucher', 'cash');

CREATE TABLE lume_accounts_cards (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES lume_profiles(id) ON DELETE CASCADE,
    household_id UUID REFERENCES lume_households(id) ON DELETE SET NULL,
    name TEXT NOT NULL,
    account_type lume_account_type NOT NULL,
    icon TEXT,
    color TEXT DEFAULT '#6366f1',
    balance DECIMAL(15, 2) DEFAULT 0,
    credit_limit DECIMAL(15, 2),
    closing_day INTEGER CHECK (closing_day IS NULL OR (closing_day BETWEEN 1 AND 28)),
    due_day INTEGER CHECK (due_day IS NULL OR (due_day BETWEEN 1 AND 28)),
    is_shared BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- RLS para lume_accounts_cards
ALTER TABLE lume_accounts_cards ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view their own accounts"
    ON lume_accounts_cards FOR SELECT
    TO authenticated
    USING (user_id = (SELECT auth.uid()));

CREATE POLICY "Users can view shared household accounts"
    ON lume_accounts_cards FOR SELECT
    TO authenticated
    USING (
        is_shared = TRUE
        AND household_id IS NOT NULL
        AND EXISTS (
            SELECT 1 FROM lume_household_members
            WHERE household_id = lume_accounts_cards.household_id
            AND user_id = (SELECT auth.uid())
        )
    );

CREATE POLICY "Users can insert their own accounts"
    ON lume_accounts_cards FOR INSERT
    TO authenticated
    WITH CHECK (user_id = (SELECT auth.uid()));

CREATE POLICY "Users can update their own accounts"
    ON lume_accounts_cards FOR UPDATE
    TO authenticated
    USING (user_id = (SELECT auth.uid()))
    WITH CHECK (user_id = (SELECT auth.uid()));

CREATE POLICY "Users can delete their own accounts"
    ON lume_accounts_cards FOR DELETE
    TO authenticated
    USING (user_id = (SELECT auth.uid()));

-- ====================================================================
-- CATEGORIAS (HIERÁRQUICAS)
-- ====================================================================

CREATE TYPE lume_category_type AS ENUM ('expense', 'income');

CREATE TABLE lume_categories (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID REFERENCES lume_profiles(id) ON DELETE CASCADE,
    household_id UUID REFERENCES lume_households(id) ON DELETE CASCADE,
    parent_id UUID REFERENCES lume_categories(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    icon TEXT,
    color TEXT DEFAULT '#6366f1',
    category_type lume_category_type NOT NULL,
    is_system BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    CONSTRAINT lume_categories_ownership_check CHECK (
        (user_id IS NOT NULL AND household_id IS NULL)
        OR (user_id IS NULL AND household_id IS NOT NULL)
        OR (user_id IS NULL AND household_id IS NULL AND is_system = TRUE)
    )
);

-- RLS para lume_categories
ALTER TABLE lume_categories ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view system categories"
    ON lume_categories FOR SELECT
    TO authenticated
    USING (is_system = TRUE);

CREATE POLICY "Users can view their own categories"
    ON lume_categories FOR SELECT
    TO authenticated
    USING (user_id = (SELECT auth.uid()));

CREATE POLICY "Users can view household categories"
    ON lume_categories FOR SELECT
    TO authenticated
    USING (
        household_id IS NOT NULL
        AND EXISTS (
            SELECT 1 FROM lume_household_members
            WHERE household_id = lume_categories.household_id
            AND user_id = (SELECT auth.uid())
        )
    );

CREATE POLICY "Users can insert their own categories"
    ON lume_categories FOR INSERT
    TO authenticated
    WITH CHECK (
        is_system = FALSE
        AND (
            (user_id = (SELECT auth.uid()) AND household_id IS NULL)
            OR (
                household_id IS NOT NULL
                AND EXISTS (
                    SELECT 1 FROM lume_household_members
                    WHERE household_id = lume_categories.household_id
                    AND user_id = (SELECT auth.uid())
                )
            )
        )
    );

CREATE POLICY "Users can update their own categories"
    ON lume_categories FOR UPDATE
    TO authenticated
    USING (
        is_system = FALSE
        AND (
            user_id = (SELECT auth.uid())
            OR (
                household_id IS NOT NULL
                AND EXISTS (
                    SELECT 1 FROM lume_household_members
                    WHERE household_id = lume_categories.household_id
                    AND user_id = (SELECT auth.uid())
                )
            )
        )
    )
    WITH CHECK (
        is_system = FALSE
        AND (
            user_id = (SELECT auth.uid())
            OR (
                household_id IS NOT NULL
                AND EXISTS (
                    SELECT 1 FROM lume_household_members
                    WHERE household_id = lume_categories.household_id
                    AND user_id = (SELECT auth.uid())
                )
            )
        )
    );

-- ====================================================================
-- TRANSAÇÕES
-- ====================================================================

CREATE TYPE lume_transaction_type AS ENUM ('expense', 'income', 'transfer');
CREATE TYPE lume_transaction_status AS ENUM ('pending', 'completed', 'cancelled');

CREATE TABLE lume_transactions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES lume_profiles(id) ON DELETE CASCADE,
    household_id UUID REFERENCES lume_households(id) ON DELETE SET NULL,
    account_id UUID REFERENCES lume_accounts_cards(id) ON DELETE SET NULL,
    category_id UUID REFERENCES lume_categories(id) ON DELETE SET NULL,
    transaction_type lume_transaction_type NOT NULL,
    amount DECIMAL(15, 2) NOT NULL CHECK (amount > 0),
    description TEXT,
    notes TEXT,
    transaction_date DATE NOT NULL,
    status lume_transaction_status DEFAULT 'completed',
    is_recurring BOOLEAN DEFAULT FALSE,
    recurrence_rule TEXT,
    installment_number INTEGER,
    installment_total INTEGER,
    parent_transaction_id UUID REFERENCES lume_transactions(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- Índices para performance
CREATE INDEX idx_lume_transactions_user_date ON lume_transactions(user_id, transaction_date DESC);
CREATE INDEX idx_lume_transactions_household_date ON lume_transactions(household_id, transaction_date DESC);
CREATE INDEX idx_lume_transactions_account ON lume_transactions(account_id);
CREATE INDEX idx_lume_transactions_category ON lume_transactions(category_id);

-- RLS para lume_transactions
ALTER TABLE lume_transactions ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view their own transactions"
    ON lume_transactions FOR SELECT
    TO authenticated
    USING (user_id = (SELECT auth.uid()));

CREATE POLICY "Users can view household transactions"
    ON lume_transactions FOR SELECT
    TO authenticated
    USING (
        household_id IS NOT NULL
        AND EXISTS (
            SELECT 1 FROM lume_household_members
            WHERE household_id = lume_transactions.household_id
            AND user_id = (SELECT auth.uid())
        )
    );

CREATE POLICY "Users can insert their own transactions"
    ON lume_transactions FOR INSERT
    TO authenticated
    WITH CHECK (user_id = (SELECT auth.uid()));

CREATE POLICY "Users can update their own transactions"
    ON lume_transactions FOR UPDATE
    TO authenticated
    USING (user_id = (SELECT auth.uid()))
    WITH CHECK (user_id = (SELECT auth.uid()));

CREATE POLICY "Users can delete their own transactions"
    ON lume_transactions FOR DELETE
    TO authenticated
    USING (user_id = (SELECT auth.uid()));

-- ====================================================================
-- DIVISÕES DE TRANSAÇÃO (PARA MODO FAMÍLIA)
-- ====================================================================

CREATE TYPE lume_split_type AS ENUM ('equal', 'proportional', 'percentage', 'fixed_amount', 'full');

CREATE TABLE lume_transaction_splits (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    transaction_id UUID NOT NULL REFERENCES lume_transactions(id) ON DELETE CASCADE,
    member_id UUID NOT NULL REFERENCES lume_household_members(id) ON DELETE CASCADE,
    split_type lume_split_type NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    percentage DECIMAL(5, 2),
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- Índice para performance
CREATE INDEX idx_lume_transaction_splits_transaction ON lume_transaction_splits(transaction_id);

-- RLS para lume_transaction_splits
ALTER TABLE lume_transaction_splits ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view splits of transactions they can see"
    ON lume_transaction_splits FOR SELECT
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM lume_transactions
            WHERE id = lume_transaction_splits.transaction_id
            AND (
                user_id = (SELECT auth.uid())
                OR (
                    household_id IS NOT NULL
                    AND EXISTS (
                        SELECT 1 FROM lume_household_members
                        WHERE household_id = lume_transactions.household_id
                        AND user_id = (SELECT auth.uid())
                    )
                )
            )
        )
    );

CREATE POLICY "Users can insert splits for their transactions"
    ON lume_transaction_splits FOR INSERT
    TO authenticated
    WITH CHECK (
        EXISTS (
            SELECT 1 FROM lume_transactions
            WHERE id = lume_transaction_splits.transaction_id
            AND user_id = (SELECT auth.uid())
        )
    );

-- ====================================================================
-- ACERTOS ENTRE O CASAL
-- ====================================================================

CREATE TYPE lume_settlement_status AS ENUM ('pending', 'completed', 'cancelled');

CREATE TABLE lume_settlements (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    household_id UUID NOT NULL REFERENCES lume_households(id) ON DELETE CASCADE,
    payer_id UUID NOT NULL REFERENCES lume_household_members(id) ON DELETE CASCADE,
    receiver_id UUID NOT NULL REFERENCES lume_household_members(id) ON DELETE CASCADE,
    amount DECIMAL(15, 2) NOT NULL CHECK (amount > 0),
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    status lume_settlement_status DEFAULT 'pending',
    notes TEXT,
    settled_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- Índice para performance
CREATE INDEX idx_lume_settlements_household_period ON lume_settlements(household_id, period_start DESC);

-- RLS para lume_settlements
ALTER TABLE lume_settlements ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Household members can view settlements"
    ON lume_settlements FOR SELECT
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM lume_household_members
            WHERE household_id = lume_settlements.household_id
            AND user_id = (SELECT auth.uid())
        )
    );

CREATE POLICY "Household members can create settlements"
    ON lume_settlements FOR INSERT
    TO authenticated
    WITH CHECK (
        EXISTS (
            SELECT 1 FROM lume_household_members
            WHERE household_id = lume_settlements.household_id
            AND user_id = (SELECT auth.uid())
        )
    );

CREATE POLICY "Household members can update settlements"
    ON lume_settlements FOR UPDATE
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM lume_household_members
            WHERE household_id = lume_settlements.household_id
            AND user_id = (SELECT auth.uid())
        )
    )
    WITH CHECK (
        EXISTS (
            SELECT 1 FROM lume_household_members
            WHERE household_id = lume_settlements.household_id
            AND user_id = (SELECT auth.uid())
        )
    );

-- ====================================================================
-- COFRINHOS
-- ====================================================================

CREATE TABLE lume_piggy_banks (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES lume_profiles(id) ON DELETE CASCADE,
    household_id UUID REFERENCES lume_households(id) ON DELETE SET NULL,
    name TEXT NOT NULL,
    icon TEXT,
    color TEXT DEFAULT '#6366f1',
    target_amount DECIMAL(15, 2),
    current_amount DECIMAL(15, 2) DEFAULT 0,
    target_date DATE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- RLS para lume_piggy_banks
ALTER TABLE lume_piggy_banks ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view their own piggy banks"
    ON lume_piggy_banks FOR SELECT
    TO authenticated
    USING (user_id = (SELECT auth.uid()));

CREATE POLICY "Users can view household piggy banks"
    ON lume_piggy_banks FOR SELECT
    TO authenticated
    USING (
        household_id IS NOT NULL
        AND EXISTS (
            SELECT 1 FROM lume_household_members
            WHERE household_id = lume_piggy_banks.household_id
            AND user_id = (SELECT auth.uid())
        )
    );

CREATE POLICY "Users can insert their own piggy banks"
    ON lume_piggy_banks FOR INSERT
    TO authenticated
    WITH CHECK (user_id = (SELECT auth.uid()));

CREATE POLICY "Users can update their own piggy banks"
    ON lume_piggy_banks FOR UPDATE
    TO authenticated
    USING (user_id = (SELECT auth.uid()))
    WITH CHECK (user_id = (SELECT auth.uid()));

CREATE POLICY "Users can delete their own piggy banks"
    ON lume_piggy_banks FOR DELETE
    TO authenticated
    USING (user_id = (SELECT auth.uid()));

-- ====================================================================
-- LEMBRETES
-- ====================================================================

CREATE TYPE lume_reminder_type AS ENUM ('bill_due', 'card_closing', 'piggy_bank_target', 'custom');
CREATE TYPE lume_reminder_status AS ENUM ('active', 'dismissed', 'completed');

CREATE TABLE lume_reminders (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES lume_profiles(id) ON DELETE CASCADE,
    household_id UUID REFERENCES lume_households(id) ON DELETE SET NULL,
    reminder_type lume_reminder_type NOT NULL,
    title TEXT NOT NULL,
    description TEXT,
    due_date DATE NOT NULL,
    status lume_reminder_status DEFAULT 'active',
    related_transaction_id UUID REFERENCES lume_transactions(id) ON DELETE SET NULL,
    related_account_id UUID REFERENCES lume_accounts_cards(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- Índice para performance
CREATE INDEX idx_lume_reminders_user_due ON lume_reminders(user_id, due_date);

-- RLS para lume_reminders
ALTER TABLE lume_reminders ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view their own reminders"
    ON lume_reminders FOR SELECT
    TO authenticated
    USING (user_id = (SELECT auth.uid()));

CREATE POLICY "Users can view household reminders"
    ON lume_reminders FOR SELECT
    TO authenticated
    USING (
        household_id IS NOT NULL
        AND EXISTS (
            SELECT 1 FROM lume_household_members
            WHERE household_id = lume_reminders.household_id
            AND user_id = (SELECT auth.uid())
        )
    );

CREATE POLICY "Users can insert their own reminders"
    ON lume_reminders FOR INSERT
    TO authenticated
    WITH CHECK (user_id = (SELECT auth.uid()));

CREATE POLICY "Users can update their own reminders"
    ON lume_reminders FOR UPDATE
    TO authenticated
    USING (user_id = (SELECT auth.uid()))
    WITH CHECK (user_id = (SELECT auth.uid()));

CREATE POLICY "Users can delete their own reminders"
    ON lume_reminders FOR DELETE
    TO authenticated
    USING (user_id = (SELECT auth.uid()));

-- ====================================================================
-- TRIGGERS PARA ATUALIZAÇÃO AUTOMÁTICA DE updated_at
-- ====================================================================

CREATE OR REPLACE FUNCTION lume_update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_lume_profiles_updated_at
    BEFORE UPDATE ON lume_profiles
    FOR EACH ROW EXECUTE FUNCTION lume_update_updated_at_column();

CREATE TRIGGER update_lume_user_preferences_updated_at
    BEFORE UPDATE ON lume_user_preferences
    FOR EACH ROW EXECUTE FUNCTION lume_update_updated_at_column();

CREATE TRIGGER update_lume_households_updated_at
    BEFORE UPDATE ON lume_households
    FOR EACH ROW EXECUTE FUNCTION lume_update_updated_at_column();

CREATE TRIGGER update_lume_accounts_cards_updated_at
    BEFORE UPDATE ON lume_accounts_cards
    FOR EACH ROW EXECUTE FUNCTION lume_update_updated_at_column();

CREATE TRIGGER update_lume_categories_updated_at
    BEFORE UPDATE ON lume_categories
    FOR EACH ROW EXECUTE FUNCTION lume_update_updated_at_column();

CREATE TRIGGER update_lume_transactions_updated_at
    BEFORE UPDATE ON lume_transactions
    FOR EACH ROW EXECUTE FUNCTION lume_update_updated_at_column();

CREATE TRIGGER update_lume_settlements_updated_at
    BEFORE UPDATE ON lume_settlements
    FOR EACH ROW EXECUTE FUNCTION lume_update_updated_at_column();

CREATE TRIGGER update_lume_piggy_banks_updated_at
    BEFORE UPDATE ON lume_piggy_banks
    FOR EACH ROW EXECUTE FUNCTION lume_update_updated_at_column();

CREATE TRIGGER update_lume_reminders_updated_at
    BEFORE UPDATE ON lume_reminders
    FOR EACH ROW EXECUTE FUNCTION lume_update_updated_at_column();

-- ====================================================================
-- DADOS INICIAIS: CATEGORIAS DO SISTEMA
-- ====================================================================

-- Categorias de Despesa
INSERT INTO lume_categories (name, icon, color, category_type, is_system) VALUES
    ('Alimentação', '🍽️', '#ef4444', 'expense', TRUE),
    ('Transporte', '🚗', '#f59e0b', 'expense', TRUE),
    ('Moradia', '🏠', '#3b82f6', 'expense', TRUE),
    ('Saúde', '⚕️', '#10b981', 'expense', TRUE),
    ('Educação', '📚', '#8b5cf6', 'expense', TRUE),
    ('Lazer', '🎉', '#ec4899', 'expense', TRUE),
    ('Vestuário', '👔', '#06b6d4', 'expense', TRUE),
    ('Outros', '📦', '#6b7280', 'expense', TRUE);

-- Categorias de Receita
INSERT INTO lume_categories (name, icon, color, category_type, is_system) VALUES
    ('Salário', '💰', '#10b981', 'income', TRUE),
    ('Freelance', '💼', '#3b82f6', 'income', TRUE),
    ('Investimentos', '📈', '#8b5cf6', 'income', TRUE),
    ('Outros', '💵', '#6b7280', 'income', TRUE);

-- ====================================================================
-- TRIGGER PARA AUTO-CRIAÇÃO DE PERFIL E PREFERÊNCIAS
-- ====================================================================
-- IMPORTANTE: Usa nome exclusivo (on_auth_user_created_lume) para não
-- colidir com o trigger do app "Tá Feito" (on_auth_user_created)
-- que também escuta INSERT em auth.users no mesmo projeto Supabase

-- Função para criar perfil e preferências quando um novo usuário se cadastra
CREATE OR REPLACE FUNCTION public.handle_new_lume_user()
RETURNS TRIGGER AS $$
BEGIN
    -- Criar perfil do usuário (ON CONFLICT DO NOTHING para evitar erro se já existir)
    INSERT INTO public.lume_profiles (id, display_name, avatar_url)
    VALUES (
        NEW.id,
        COALESCE(NEW.raw_user_meta_data->>'display_name', NEW.email),
        NEW.raw_user_meta_data->>'avatar_url'
    )
    ON CONFLICT (id) DO NOTHING;
    
    -- Criar preferências padrão do usuário
    INSERT INTO public.lume_user_preferences (user_id)
    VALUES (NEW.id)
    ON CONFLICT (user_id) DO NOTHING;
    
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Trigger com nome exclusivo do Lume
CREATE TRIGGER on_auth_user_created_lume
    AFTER INSERT ON auth.users
    FOR EACH ROW EXECUTE FUNCTION public.handle_new_lume_user();

-- ====================================================================
-- FIM DO SCHEMA
-- ====================================================================

-- Comentários para documentação
COMMENT ON TABLE lume_profiles IS 'Perfis de usuário do Lume (referencia auth.users)';
COMMENT ON TABLE lume_user_preferences IS 'Preferências de customização e configurações do usuário';
COMMENT ON TABLE lume_households IS 'Grupos familiares para controle financeiro compartilhado';
COMMENT ON TABLE lume_household_members IS 'Membros de um grupo familiar';
COMMENT ON TABLE lume_household_invites IS 'Convites para entrar em um grupo familiar';
COMMENT ON TABLE lume_accounts_cards IS 'Contas bancárias e cartões';
COMMENT ON TABLE lume_categories IS 'Categorias e subcategorias de transações';
COMMENT ON TABLE lume_transactions IS 'Transações financeiras (despesas, receitas, transferências)';
COMMENT ON TABLE lume_transaction_splits IS 'Divisões de despesas no modo família';
COMMENT ON TABLE lume_settlements IS 'Acertos financeiros entre membros do grupo familiar';
COMMENT ON TABLE lume_piggy_banks IS 'Cofrinhos para metas de economia';
COMMENT ON TABLE lume_reminders IS 'Lembretes e notificações';

COMMENT ON FUNCTION public.handle_new_lume_user() IS 'Função trigger exclusiva do Lume para criar perfil e preferências ao cadastrar usuário';
COMMENT ON TRIGGER on_auth_user_created_lume ON auth.users IS 'Trigger exclusiva do Lume (não conflita com trigger do Tá Feito)';
