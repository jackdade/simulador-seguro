-- Produtos fictícios para o simulador abrir pronto para uso.
insert into produto (nome, idade_minima, idade_maxima, taxa_por_mil, premio_minimo) values
    ('Prestamista Essencial', 18, 65, 0.3500, 50.00),
    ('Prestamista Completo', 18, 70, 0.6200, 90.00),
    ('Prestamista Sênior', 60, 80, 1.4500, 150.00)
on conflict do nothing;
