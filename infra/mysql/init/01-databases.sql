CREATE DATABASE IF NOT EXISTS laundro_orders;
CREATE DATABASE IF NOT EXISTS laundro_payments;

GRANT ALL PRIVILEGES ON laundro_orders.* TO 'laundro'@'%';
GRANT ALL PRIVILEGES ON laundro_payments.* TO 'laundro'@'%';
FLUSH PRIVILEGES;

