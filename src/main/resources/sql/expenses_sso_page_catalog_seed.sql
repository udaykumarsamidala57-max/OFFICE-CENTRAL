-- Run on the SRS authentication database (inventory) after page_catalog_schema.sql.
-- Registers the "Open Expenses" menu item. Grant it on the Page Access screen to the
-- users or roles who should see Expenses. Expenses still decides their branch and role.
USE inventory;

INSERT IGNORE INTO app_pages (page_code, page_name, page_url) VALUES
    ('OPEN_EXPENSES', 'Open Expenses', '/expenses/open');

SELECT page_id, page_code, page_name, page_url FROM app_pages WHERE page_code = 'OPEN_EXPENSES';
