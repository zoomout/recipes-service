CREATE TABLE recipe
(
    id           UUID PRIMARY KEY,
    name         VARCHAR(255)             NOT NULL,
    instructions VARCHAR(10000)           NOT NULL,
    servings     INTEGER                  NOT NULL,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at   TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_recipe_servings ON recipe (servings);
CREATE INDEX idx_recipe_name ON recipe (name);
