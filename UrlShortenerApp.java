import java.awt.Desktop;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;

public class UrlShortenerApp {

    static Map<String, ShortLink> database = new HashMap<>();
    
    static String currentUserUuid = UUID.randomUUID().toString();
    
    static Scanner scanner = new Scanner(System.in);

    static class ShortLink {
        String originalUrl;
        String ownerUuid;
        int maxClicks;
        int currentClicks;
        LocalDateTime expiryTime;

        public ShortLink(String originalUrl, String ownerUuid, int maxClicks, LocalDateTime expiryTime) {
            this.originalUrl = originalUrl;
            this.ownerUuid = ownerUuid;
            this.maxClicks = maxClicks;
            this.currentClicks = 0;
            this.expiryTime = expiryTime;
        }

        public boolean isActive() {
            return currentClicks < maxClicks && LocalDateTime.now().isBefore(expiryTime);
        }
    }

    public static void main(String[] args) {
        System.out.println("Сервис сокращения ссылок");
        System.out.println("Ваш UUID (сохраните его для доступа к ссылкам): " + currentUserUuid);
        
        while (true) {
            System.out.println("\nМеню:");
            System.out.println("1. Сократить новую ссылку");
            System.out.println("2. Перейти по короткой ссылке");
            System.out.println("3. Мои ссылки (статистика)");
            System.out.println("4. Удалить ссылку");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    createLink();
                    break;
                case "2":
                    visitLink();
                    break;
                case "3":
                    showMyLinks();
                    break;
                case "4":
                    deleteLink();
                    break;
                case "0":
                    System.out.println("До свидания!");
                    return;
                default:
                    System.out.println("Неверный пункт меню.");
            }
        }
    }

    static void createLink() {
        System.out.print("Введите длинный URL (например, https://ya.ru): ");
        String url = scanner.nextLine();
        
        System.out.print("Введите лимит переходов (например, 5): ");
        int limit = Integer.parseInt(scanner.nextLine());

        String shortCode = generateShortCode();
        
        LocalDateTime expiry = LocalDateTime.now().plusHours(1);

        ShortLink link = new ShortLink(url, currentUserUuid, limit, expiry);
        database.put(shortCode, link);

        System.out.println("Ссылка создана!");
        System.out.println("Короткий код: " + shortCode);
        System.out.println("Время жизни до: " + expiry);
    }

    static void visitLink() {
        System.out.print("Введите короткий код: ");
        String code = scanner.nextLine();

        ShortLink link = database.get(code);

        if (link == null) {
            System.out.println("Ошибка: Ссылка не найдена.");
            return;
        }

        if (!link.isActive()) {
            System.out.println("Уведомление: Срок действия ссылки истек или исчерпан лимит переходов!");
            return;
        }

        link.currentClicks++;
        
        System.out.println("Перенаправление на: " + link.originalUrl);
        System.out.println("Осталось переходов: " + (link.maxClicks - link.currentClicks));

        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(link.originalUrl));
            } else {
                System.out.println("(Графический интерфейс не поддерживается на этом сервере, откройте ссылку вручную)");
            }
        } catch (Exception e) {
            System.out.println("Не удалось открыть браузер автоматически. Откройте ссылку вручную.");
        }
    }

    // 3. Просмотр своих ссылок
    static void showMyLinks() {
        System.out.println("\nВаши ссылки");
        boolean hasLinks = false;
        
        for (Map.Entry<String, ShortLink> entry : database.entrySet()) {
            ShortLink link = entry.getValue();
            if (link.ownerUuid.equals(currentUserUuid)) {
                hasLinks = true;
                String status = link.isActive() ? "Активна" : "Истекла/Заблокирована";
                System.out.println("Код: " + entry.getKey() + 
                                   " | URL: " + link.originalUrl + 
                                   " | Переходов: " + link.currentClicks + "/" + link.maxClicks + 
                                   " | Статус: " + status);
            }
        }
        
        if (!hasLinks) {
            System.out.println("У вас пока нет созданных ссылок.");
        }
    }

    static void deleteLink() {
        System.out.print("Введите короткий код для удаления: ");
        String code = scanner.nextLine();

        ShortLink link = database.get(code);

        if (link == null) {
            System.out.println("Ссылка не найдена.");
            return;
        }

        if (!link.ownerUuid.equals(currentUserUuid)) {
            System.out.println("Ошибка: У вас нет прав на удаление этой ссылки (вы не её создатель).");
            return;
        }

        database.remove(code);
        System.out.println("Ссылка успешно удалена.");
    }

    static String generateShortCode() {
        return UUID.randomUUID().toString().substring(0, 6);
    }
}