---
id: mouse-2
title: Grupos de amigos (organização e adição em lote na comanda)
status: done
position: 1
created_at: 2026-11-30T10:49:18.620-03:00
updated_at: 2026-11-30T10:49:31.358-03:00
author:
  name: Arthur Henrique
  email: 111461334+artuenric@users.noreply.github.com
---

# Grupos de amigos (organização e adição em lote na comanda)

## Description

Permitir agrupar amigos em grupos opcionais (um amigo não precisa pertencer a um grupo). Exibir filtro/visualização com e sem grupo na tela de Amigos (FriendScreen) e no bottom sheet de seleção de amigos da comanda (CheckDetailScreen). Permitir adicionar todos os integrantes de um grupo na comanda de uma só vez, mantendo a remoção individual (um amigo por vez) dentro da comanda.

## Todo

- [x] Modelar entidades Room (FriendGroupEntity e relação N:N FriendGroupCrossRef) e migração de banco
- [x] Criar DAOs, Repository e UseCases para CRUD de grupos e vinculação opcional de amigos
- [x] Adicionar filtro por grupo (Todos / grupos / criar grupo) na FriendScreen
- [x] Atualizar SelectFriendsBottomSheet na CheckDetailScreen para listar grupos e adicionar todos os membros do grupo de uma vez
- [x] Garantir remoção individual (um amigo por vez) na comanda e evitar duplicação ao adicionar grupo com membros já presentes

## Comments
