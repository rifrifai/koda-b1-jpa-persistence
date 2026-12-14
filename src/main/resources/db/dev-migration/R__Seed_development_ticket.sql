INSERT INTO tickets (name, price, stock)

SELECT seed.name, seed.price, seed.stock
FROM (VALUES ('Fufufafa', 30000.00, 5),
            ('El Classico', 20000.00, 5),
            ('El Al Dul', 40000.00, 43))
    AS seed(name, price, stock)
    WHERE NOT EXISTS(
        SELECT 1
        FROM tickets AS existing
        WHERE existing.name = seed.name
    );

