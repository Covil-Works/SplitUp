---
id: mouse-1
title: Busca geral na tela de Histórico
status: done
position: 0
created_at: 2026-11-30T10:49:17.010-03:00
updated_at: 2026-11-30T10:49:29.720-03:00
author:
  name: Arthur Henrique
  email: 111461334+artuenric@users.noreply.github.com
---

# Busca geral na tela de Histórico

## Description

Implementar barra de pesquisa com lupa na tela de Histórico (HistoryScreen) para buscar comandas pagas por nome da comanda, nome de amigos participantes, nomes de itens e valores (pesquisa geral unificada).

## Todo

- [x] Criar query de busca geral no CheckDao/HistoryRepository (nome da comanda, participantes, itens e valor)
- [x] Adicionar campo de busca (searchQuery) no HistoryScreenState e HistoryViewModel com debounce
- [x] Implementar barra de pesquisa com ícone de lupa na HistoryScreen seguindo o DESIGN.md
- [x] Tratar estado vazio quando a busca não retornar resultados

## Comments
