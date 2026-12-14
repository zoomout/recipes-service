CREATE TABLE recipe
(
    id           UUID PRIMARY KEY,
    name         VARCHAR(255)             NOT NULL,
    instructions VARCHAR(10000)           NOT NULL,
    servings     INTEGER                  NOT NULL,
    created_by   UUID                     NOT NULL,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at   TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE recipe_ingredient
(
    recipe_id  UUID         NOT NULL REFERENCES recipe (id) ON DELETE CASCADE,
    ingredient VARCHAR(255) NOT NULL,
    vegetarian BOOLEAN      NOT NULL,
    quantity   INTEGER      NOT NULL,
    unit       VARCHAR(8)   NOT NULL,
    position   INTEGER      NOT NULL,
    PRIMARY KEY (recipe_id, position),
    CONSTRAINT uq_recipe_ingredient_name UNIQUE (recipe_id, ingredient)
);

CREATE INDEX idx_recipe_servings ON recipe (servings);
CREATE INDEX idx_recipe_name ON recipe (name);
CREATE INDEX idx_recipe_created_at ON recipe (created_at);
CREATE INDEX idx_recipe_updated_at ON recipe (updated_at);
CREATE INDEX idx_recipe_ingredient_lookup ON recipe_ingredient (ingredient, recipe_id);
