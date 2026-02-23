package org.example.view;
import org.example.daos.OrderDao;
import org.example.daos.PartDao;
import org.example.model.OrderStatus;
import org.example.model.Part;
import org.example.service.InventoryService;

import java.math.BigDecimal;
import java.util.Scanner;

public class ConsoleApp {
    private final PartDao partDao;
    private final OrderDao orderDao;
    private final InventoryService inventoryService;

    public ConsoleApp(PartDao partDao, OrderDao orderDao, InventoryService inventoryService) {
        this.partDao = partDao;
        this.orderDao = orderDao;
        this.inventoryService = inventoryService;
    }

    public void run() {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("""
                    
                    === SERVICE CENTER ===
                    1) Добавить запчасть
                    2) Список запчастей
                    3) Поиск запчастей по названию (LIKE)
                    4) Создать заказ (транзакция)
                    5) Список заказов
                    6) Фильтр заказов по статусу
                    7) Обновить статус заказа
                    0) Выход
                    """);

            System.out.print("Выбор: ");
            String cmd = sc.nextLine().trim();

            switch (cmd) {
                case "1" -> addPart(sc);
                case "2" -> listParts();
                case "3" -> searchParts(sc);
                case "4" -> createOrder(sc);
                case "5" -> listOrders();
                case "6" -> filterOrders(sc);
                case "7" -> updateOrderStatus(sc);
                case "0" -> {
                    System.out.println("Пока!");
                    return;
                }
                default -> System.out.println("Неизвестная команда");
            }
        }
    }

    private void addPart(Scanner sc) {
        System.out.print("Название: ");
        String name = sc.nextLine().trim();

        System.out.print("Цена: ");
        BigDecimal price = new BigDecimal(sc.nextLine().trim());

        System.out.print("Количество: ");
        int qty = Integer.parseInt(sc.nextLine().trim());

        long id = partDao.create(new Part(name, price, qty));
        System.out.println("Добавлено. id=" + id);
    }

    private void listParts() {
        partDao.findAll().forEach(System.out::println);
    }

    private void searchParts(Scanner sc) {
        System.out.print("Введите часть названия: ");
        String q = sc.nextLine().trim();
        partDao.findByNameLike("%" + q + "%").forEach(System.out::println);
    }

    private void createOrder(Scanner sc) {
        System.out.print("Имя клиента: ");
        String customer = sc.nextLine().trim();

        System.out.print("ID запчасти: ");
        long partId = Long.parseLong(sc.nextLine().trim());

        System.out.print("Количество: ");
        int qty = Integer.parseInt(sc.nextLine().trim());

        long orderId = inventoryService.placeOrder(customer, partId, qty);
        if (orderId > 0) {
            System.out.println("Заказ создан. id=" + orderId);
        } else if (orderId == -1) {
            System.out.println("Ошибка: запчасть не найдена");
        } else if (orderId == -2) {
            System.out.println("Ошибка: недостаточно на складе");
        } else {
            System.out.println("Ошибка создания заказа. Код=" + orderId);
        }
    }

    private void listOrders() {
        orderDao.findAll().forEach(System.out::println);
    }

    private void filterOrders(Scanner sc) {
        System.out.println("Статусы: NEW, IN_PROGRESS, DONE, CANCELED");
        System.out.print("Введите статус: ");
        OrderStatus st = OrderStatus.valueOf(sc.nextLine().trim().toUpperCase());
        orderDao.findByStatus(st).forEach(System.out::println);
    }

    private void updateOrderStatus(Scanner sc) {
        System.out.print("ID заказа: ");
        long id = Long.parseLong(sc.nextLine().trim());

        System.out.println("Статусы: NEW, IN_PROGRESS, DONE, CANCELED");
        System.out.print("Новый статус: ");
        OrderStatus st = OrderStatus.valueOf(sc.nextLine().trim().toUpperCase());

        boolean ok = orderDao.updateStatus(id, st);
        System.out.println(ok ? "Обновлено" : "Не найден заказ");
    }
}
