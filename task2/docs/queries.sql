-- Run these in http://localhost:8081/console after connecting to jdbc:h2:mem:testdb.
-- Create/update/delete products through Swagger or Postman, then run these again.
SELECT id, name FROM products ORDER BY id;
SELECT COUNT(*) AS product_count FROM products;
SELECT * FROM information_schema.columns WHERE table_name = 'PRODUCTS';
