# Restaurant Management System

## Problem

Managing a restaurant manually (tracking which tables are free, what's on the menu, and what each table ordered) is slow and error-prone. This system centralizes everything in a database so staff can quickly manage menu items, tables, and orders from one place.

## What does this app do?

A terminal-based restaurant management system for waiters and managers. It allows managing menu items, tables, and orders using a MariaDB database. The system performs full CRUD operations (Create, Read, Update, Delete) with input validation and error handling.

## How it works

The app runs in the terminal. The user navigates through menus to:

- Add, view, update, and delete menu items (food and drinks)
- Manage restaurant tables (availability, capacity)
- Create and manage orders linked to tables
- View order details and totals

All data is stored in a MariaDB database. The app uses JDBC with prepared statements to communicate with the database.
