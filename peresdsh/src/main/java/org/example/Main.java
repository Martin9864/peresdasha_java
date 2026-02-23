package org.example;

import org.example.config.DbConfig;
import org.example.config.DbManager;
import org.example.config.SchemaInitializer;
import org.example.daos.OrderDao;
import org.example.daos.PartDao;
import org.example.daos.OrderDaoImpl;
import org.example.daos.PartDaoImpl;
import org.example.service.InventoryService;
import org.example.view.ConsoleApp;

public class Main {

    public static void main(String[] args) {

        DbConfig config = new DbConfig();
        DbManager dbManager = new DbManager(config.getUrl());

        new SchemaInitializer(dbManager).init();

        PartDao partDao = new PartDaoImpl(dbManager);
        OrderDao orderDao = new OrderDaoImpl(dbManager);


        InventoryService inventoryService = new InventoryService(dbManager);

        ConsoleApp app = new ConsoleApp(partDao, orderDao, inventoryService);
        app.run();
    }
}