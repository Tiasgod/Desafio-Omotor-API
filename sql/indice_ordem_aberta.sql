CREATE UNIQUE INDEX IF NOT EXISTS uk_ordem_aberta_por_cliente
ON ordens_servico (cliente_id)
WHERE status = 'ABERTA';
