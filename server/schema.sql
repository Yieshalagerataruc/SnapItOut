CREATE TABLE templates (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    image LONGTEXT NOT NULL, -- storing base64 string for simplicity in this lightweight example
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
