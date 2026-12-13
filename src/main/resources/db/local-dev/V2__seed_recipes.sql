INSERT INTO recipe (id, name, instructions, servings, created_by, created_at, updated_at)
VALUES ('11111111-1111-1111-1111-111111111101', 'Recipe A',
        'Step one: mix the ingredients. Step two: bake in the oven.',
        4, 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('11111111-1111-1111-1111-111111111102', 'Recipe B',
        'Step one: mix the ingredients. Step two: fry in the pan.',
        4, 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('11111111-1111-1111-1111-111111111103', 'Recipe C',
        'Step one: boil the ingredients.',
        4, 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('11111111-1111-1111-1111-111111111104', 'Recipe D',
        'Step one: bake in the oven.',
        2, 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('11111111-1111-1111-1111-111111111105', 'Recipe E',
        'Step one: mix and serve.',
        2, 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO recipe_ingredient (recipe_id, ingredient, vegetarian, quantity, unit, position)
VALUES ('11111111-1111-1111-1111-111111111101', 'ingredient-a', TRUE, 100, 'g', 0),
       ('11111111-1111-1111-1111-111111111101', 'ingredient-b', TRUE, 200, 'g', 1),
       ('11111111-1111-1111-1111-111111111102', 'ingredient-a', TRUE, 100, 'g', 0),
       ('11111111-1111-1111-1111-111111111102', 'ingredient-c', FALSE, 300, 'g', 1),
       ('11111111-1111-1111-1111-111111111103', 'ingredient-b', TRUE, 200, 'g', 0),
       ('11111111-1111-1111-1111-111111111104', 'ingredient-c', FALSE, 300, 'g', 0),
       ('11111111-1111-1111-1111-111111111105', 'ingredient-a', TRUE, 100, 'g', 0),
       ('11111111-1111-1111-1111-111111111105', 'ingredient-d', TRUE, 2, 'pc', 1);
