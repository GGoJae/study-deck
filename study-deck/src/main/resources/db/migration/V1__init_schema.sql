CREATE TABLE category (
                          id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          name VARCHAR(100) NOT NULL,

                          CONSTRAINT uk_category_name UNIQUE (name)
);

CREATE TABLE subcategory (
                             id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                             category_id BIGINT NOT NULL,
                             name VARCHAR(100) NOT NULL,

                             CONSTRAINT fk_subcategory_category
                                 FOREIGN KEY (category_id) REFERENCES category (id),

                             CONSTRAINT uk_subcategory_category_name
                                 UNIQUE (category_id, name)
);

CREATE TABLE card (
                      id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                      subcategory_id BIGINT NOT NULL,
                      title VARCHAR(200) NOT NULL,
                      content TEXT NOT NULL,

                      CONSTRAINT fk_card_subcategory
                          FOREIGN KEY (subcategory_id) REFERENCES subcategory (id)
);

CREATE INDEX idx_card_subcategory_id
    ON card (subcategory_id);
