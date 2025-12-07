package dev.n0fckgway.bot.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.bot")
public class BotProperties {

    private String token;
    private String username;
    private String channelUrl;
    private List<String> keywords = new ArrayList<>(List.of(
            "мошеннич", "мошенник", "фрод", "fraud", "скамер", "скам", "scam", "обман", "афер", "подделк",
            "подлог", "фальшив", "фишинг", "phishing", "вишинг", "смс-мошен", "спуфинг", "spoofing",
            "соц инжен", "social engineering",
            "антифрод", "anti-fraud", "anti fraud", "fraud prevention", "верификац", "биометри",
            "идентификац", "аутентификац", "otp", "одноразов", "двухфакторн", "2FA", "MFA", "парол",
            "шифрован", "шифр", "token", "токен", "токенизац", "безопасност", "security",
            "защита данных", "персональн дан", "GDPR", "PCI DSS",
            "риск", "кредитн риск", "операционн риск", "рыночн риск", "киберриск", "регулятор",
            "ЦБ", "Банк России", "надзор", "контроль", "проверка", "аудит", "соответстви",
            "compliance", "AML", "KYC", "KYB",
            "страхован", "страховк", "страховщик", "перестрахован", "страховой случай", "убыток",
            "страховой фрод", "страховой обман", "андеррайтинг",
            "кибератак", "киберугроз", "киберпреступ", "хакер", "взлом", "утечк", "троян", "malware",
            "ransomware", "ботнет", "DDoS", "вирус",
            "ИИ", "AI", "машинное обучен", "нейросет", "поведенческ анализ", "fraud detection",
            "СБП", "быстрые платежи", "Система быстрых платежей", "перевод по номеру", "кард", "карточ",
            "платежн систем", "Мир", "Visa", "Mastercard", "NFC",
            "финтех", "fintech"));
    private List<String> sources = new ArrayList<>(List.of(
            "https://tass.ru/rss/v2.xml",
            "https://www.kommersant.ru/RSS/main.xml",
            "https://www.vedomosti.ru/rss/news",
            "https://rssexport.rbc.ru/rbcnews/news/30/full.rss",
            "https://www.cbr.ru/rss/RssNews",
            "https://www.cbr.ru/rss/RssPress",
            "https://www.cbr.ru/rss/eventrss",
            "https://www.vedomosti.ru/rss/rubric/finance/banks.xml",
            "https://www.vedomosti.ru/rss/rubric/finance/markets.xml",
            "https://www.vedomosti.ru/rss/rubric/finance/insurance",
            "https://www.securitylab.ru/_services/export/rss/vulnerabilities/",
            "https://www.web3isgoinggreat.com/feed.xml",
            "https://cryptoslate.com/feed/",
            "https://www.chainalysis.com/feed/",
            "http://rsshub:1200/telegram/channel/cyberpolice_rus",
            "http://rsshub:1200/telegram/channel/mosh_zvonit",
            "http://rsshub:1200/telegram/channel/antifraudcrussia",
            "http://rsshub:1200/telegram/channel/tass_agency"));
    private Scheduler scheduler = new Scheduler();
    private Feed feed = new Feed();
    private Storage storage = new Storage();
    private Pagination pagination = new Pagination();

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getChannelUrl() {
        return channelUrl;
    }

    public void setChannelUrl(String channelUrl) {
        this.channelUrl = channelUrl;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public List<String> getSources() {
        return sources;
    }

    public void setSources(List<String> sources) {
        this.sources = sources;
    }

    public Scheduler getScheduler() {
        return scheduler;
    }

    public void setScheduler(Scheduler scheduler) {
        this.scheduler = scheduler;
    }

    public Storage getStorage() {
        return storage;
    }

    public void setStorage(Storage storage) {
        this.storage = storage;
    }

    public Pagination getPagination() {
        return pagination;
    }

    public void setPagination(Pagination pagination) {
        this.pagination = pagination;
    }

    public Feed getFeed() {
        return feed;
    }

    public void setFeed(Feed feed) {
        this.feed = feed;
    }

    public static class Scheduler {
        private String cron = "0 0 9 * * *";

        public String getCron() {
            return cron;
        }

        public void setCron(String cron) {
            this.cron = cron;
        }
    }

    public static class Storage {
        private String subscribersFile = "storage/subscribers.json";
        private String newsCacheFile = "storage/news-cache.json";
        private int maxCacheSize = 100;

        public String getSubscribersFile() {
            return subscribersFile;
        }

        public void setSubscribersFile(String subscribersFile) {
            this.subscribersFile = subscribersFile;
        }

        public String getNewsCacheFile() {
            return newsCacheFile;
        }

        public void setNewsCacheFile(String newsCacheFile) {
            this.newsCacheFile = newsCacheFile;
        }

        public int getMaxCacheSize() {
            return maxCacheSize;
        }

        public void setMaxCacheSize(int maxCacheSize) {
            this.maxCacheSize = maxCacheSize;
        }
    }

    public static class Feed {
        private String cron = "0 0/30 * * * *";

        public String getCron() {
            return cron;
        }

        public void setCron(String cron) {
            this.cron = cron;
        }
    }

    public static class Pagination {
        private int weeklySize = 10;
        private int archiveSize = 10;

        public int getWeeklySize() {
            return weeklySize;
        }

        public void setWeeklySize(int weeklySize) {
            this.weeklySize = weeklySize;
        }

        public int getArchiveSize() {
            return archiveSize;
        }

        public void setArchiveSize(int archiveSize) {
            this.archiveSize = archiveSize;
        }
    }
}
