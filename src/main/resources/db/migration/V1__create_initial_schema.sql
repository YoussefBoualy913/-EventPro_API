
-- ------------------------------------------------------------
-- Utilisateurs (héritage JOINED : utilisateur + tables filles)
-- ------------------------------------------------------------
CREATE TABLE utilisateur (
    id       UUID PRIMARY KEY,
    nom      VARCHAR(255),
    email    VARCHAR(255) NOT NULL,
    password VARCHAR(255),
    role     VARCHAR(255) NOT NULL,
    CONSTRAINT uk_utilisateur_email UNIQUE (email)
);

CREATE TABLE client (
    id        UUID PRIMARY KEY,
    telephone VARCHAR(255),
    CONSTRAINT fk_client_utilisateur FOREIGN KEY (id) REFERENCES utilisateur (id)
);

CREATE TABLE organisateur (
    id              UUID PRIMARY KEY,
    nom_organisation VARCHAR(255),
    CONSTRAINT fk_organisateur_utilisateur FOREIGN KEY (id) REFERENCES utilisateur (id)
);

CREATE TABLE administrateur (
    id UUID PRIMARY KEY,
    CONSTRAINT fk_administrateur_utilisateur FOREIGN KEY (id) REFERENCES utilisateur (id)
);

CREATE TABLE agent_controle (
    id UUID PRIMARY KEY,
    CONSTRAINT fk_agent_controle_utilisateur FOREIGN KEY (id) REFERENCES utilisateur (id)
);

-- ------------------------------------------------------------
-- Événements et catégories de billets
-- ------------------------------------------------------------
CREATE TABLE evenement (
    id                   UUID PRIMARY KEY,
    titre                VARCHAR(255),
    description          VARCHAR(255),
    lieu                 VARCHAR(255),
    date_debut           TIMESTAMP(6),
    date_fin             TIMESTAMP(6),
    date_ouverture_vente TIMESTAMP(6),
    date_cloture_vente   TIMESTAMP(6),
    capacity             INTEGER,
    statut               VARCHAR(255),
    organisateur_id      UUID,
    CONSTRAINT fk_evenement_organisateur FOREIGN KEY (organisateur_id) REFERENCES organisateur (id)
);

CREATE INDEX idx_evenement_organisateur ON evenement (organisateur_id);

CREATE TABLE ticket_category (
    id   UUID PRIMARY KEY,
    name VARCHAR(255)
);

CREATE TABLE ticket_categories_per_event (
    id                  UUID PRIMARY KEY,
    prix_unitaire       NUMERIC(10, 2),
    quantite_totale     INTEGER,
    quota_max_par_client INTEGER,
    places_reservees    INTEGER DEFAULT 0,
    places_vendues      INTEGER DEFAULT 0,
    evenement_id        UUID,
    ticketcategory_id   UUID,
    CONSTRAINT fk_tcpe_evenement FOREIGN KEY (evenement_id) REFERENCES evenement (id),
    CONSTRAINT fk_tcpe_ticket_category FOREIGN KEY (ticketcategory_id) REFERENCES ticket_category (id)
);

CREATE INDEX idx_tcpe_evenement ON ticket_categories_per_event (evenement_id);
CREATE INDEX idx_tcpe_ticket_category ON ticket_categories_per_event (ticketcategory_id);

-- ------------------------------------------------------------
-- Promotions
-- ------------------------------------------------------------
CREATE TABLE promotion (
    id                 UUID PRIMARY KEY,
    code               VARCHAR(255),
    type_reduction     VARCHAR(255),
    valeur_reduction   NUMERIC(10, 2),
    date_debut         TIMESTAMP(6),
    date_fin           TIMESTAMP(6),
    limite_utilisation INTEGER,
    nombre_utilisations INTEGER DEFAULT 0,
    evenement_id       UUID,
    CONSTRAINT uk_promotion_code UNIQUE (code),
    CONSTRAINT fk_promotion_evenement FOREIGN KEY (evenement_id) REFERENCES evenement (id)
);

CREATE INDEX idx_promotion_evenement ON promotion (evenement_id);

-- ------------------------------------------------------------
-- Réservations
-- ------------------------------------------------------------
CREATE TABLE reservation (
    id            UUID PRIMARY KEY,
    reference     VARCHAR(255),
    date_creation TIMESTAMP(6),
    date_expiration TIMESTAMP(6),
    statut        VARCHAR(255),
    montant_total NUMERIC(10, 2),
    client_id     UUID,
    promotion_id  UUID,
    CONSTRAINT uk_reservation_reference UNIQUE (reference),
    CONSTRAINT fk_reservation_client FOREIGN KEY (client_id) REFERENCES client (id),
    CONSTRAINT fk_reservation_promotion FOREIGN KEY (promotion_id) REFERENCES promotion (id)
);

CREATE INDEX idx_reservation_client ON reservation (client_id);
CREATE INDEX idx_reservation_promotion ON reservation (promotion_id);

CREATE TABLE ligne_reservation (
    id                  UUID PRIMARY KEY,
    quantite            INTEGER,
    prix_unitaire       NUMERIC(10, 2),
    sous_total          NUMERIC(10, 2),
    reservation_id      UUID,
    categorie_billet_id UUID,
    CONSTRAINT fk_ligne_reservation_reservation FOREIGN KEY (reservation_id) REFERENCES reservation (id),
    CONSTRAINT fk_ligne_reservation_categorie FOREIGN KEY (categorie_billet_id) REFERENCES ticket_categories_per_event (id)
);

CREATE INDEX idx_ligne_reservation_reservation ON ligne_reservation (reservation_id);
CREATE INDEX idx_ligne_reservation_categorie ON ligne_reservation (categorie_billet_id);

-- ------------------------------------------------------------
-- Paiements et remboursements
-- ------------------------------------------------------------
CREATE TABLE paiement (
    id             UUID PRIMARY KEY,
    reference      VARCHAR(255),
    montant        NUMERIC(10, 2),
    date_paiement  TIMESTAMP(6),
    statut         VARCHAR(255),
    reservation_id UUID,
    CONSTRAINT uk_paiement_reference UNIQUE (reference),
    CONSTRAINT uk_paiement_reservation UNIQUE (reservation_id),
    CONSTRAINT fk_paiement_reservation FOREIGN KEY (reservation_id) REFERENCES reservation (id)
);

CREATE TABLE remboursement (
    id           UUID PRIMARY KEY,
    montant      NUMERIC(10, 2),
    motif        VARCHAR(255),
    date_demande TIMESTAMP(6),
    statut       VARCHAR(255),
    paiement_id  UUID,
    CONSTRAINT fk_remboursement_paiement FOREIGN KEY (paiement_id) REFERENCES paiement (id)
);

CREATE INDEX idx_remboursement_paiement ON remboursement (paiement_id);

-- ------------------------------------------------------------
-- Billets
-- ------------------------------------------------------------
CREATE TABLE ticket (
    id                  UUID PRIMARY KEY,
    code                VARCHAR(255),
    date_emission       TIMESTAMP(6),
    date_controle       TIMESTAMP(6),
    statut              VARCHAR(255),
    ligne_reservation_id UUID,
    CONSTRAINT uk_ticket_code UNIQUE (code),
    CONSTRAINT fk_ticket_ligne_reservation FOREIGN KEY (ligne_reservation_id) REFERENCES ligne_reservation (id)
);

CREATE INDEX idx_ticket_ligne_reservation ON ticket (ligne_reservation_id);

-- ------------------------------------------------------------
-- Refresh tokens (JWT)
-- ------------------------------------------------------------
CREATE TABLE refresh_tokens (
    id             UUID PRIMARY KEY,
    utilisateur_id UUID NOT NULL,
    token_hash     VARCHAR(64) NOT NULL,
    expires_at     TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    revoked        BOOLEAN NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_refresh_tokens_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_refresh_tokens_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur (id)
);

CREATE INDEX idx_refresh_token_user ON refresh_tokens (utilisateur_id);
