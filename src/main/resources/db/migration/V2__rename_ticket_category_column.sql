ALTER TABLE ticket_categories_per_event
    RENAME COLUMN ticketcategory_id TO ticket_category_id;

ALTER INDEX idx_tcpe_ticket_category
    RENAME TO idx_tcpe_ticket_category_id;