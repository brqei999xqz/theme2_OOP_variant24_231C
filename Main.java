package designbureau;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Заказчик заказчик = new Заказчик("ООО «СеверСтрой»", "zakaz@severstroy.ru", "CUST-01");

        Конструктор ведущий = new Конструктор("Иванов Алексей Сергеевич", "ivanov@kb.ru", "ГИП / Конструктор", bd("4500.00"), 1.35);
        Конструктор железобетонщик = new Конструктор("Петрова Мария Олеговна", "petrova@kb.ru", "Конструктор КЖ", bd("3200.00"), 1.15);
        Конструктор инженерРасчетов = new Конструктор("Сидоров Дмитрий Игоревич", "sidorov@kb.ru", "Инженер-расчётчик", bd("2900.00"), 1.0);

        МногоэтажныйДом дом = new МногоэтажныйДом("ЖК «Горизонт», корпус 2", 18, 3, 14800.0, "Монолитный железобетон");
        ТехническоеЗадание тз = new ТехническоеЗадание("TZ-2026-024", LocalDate.now(), заказчик, дом, "Сейсмичность до 6 баллов, подземный паркинг, энергоэффективность B+");

        ПроектКонструкторскогоБюро проект = new ПроектКонструкторскогоБюро("PRJ-24");
        проект.зарегистрироватьТЗ(ведущий, тз);

        BigDecimal стоимостьПроектирования = проект.рассчитатьСтоимостьПроектирования();
        BigDecimal стоимостьСтроительства = проект.рассчитатьСтоимостьСтроительства();
        Счет счет = проект.выставитьСчетЗаПроектирование("INV-2026-024", стоимостьПроектирования, LocalDate.now().plusDays(14));

        БригадаКонструкторов бригада = new БригадаКонструкторов("Бригада №24", ведущий);
        List.of(ведущий, железобетонщик, инженерРасчетов).forEach(бригада::добавитьУчастника);
        проект.назначитьБригаду(бригада);

        System.out.println("=== СИСТЕМА «КОНСТРУКТОРСКОЕ БЮРО» ===");
        System.out.println(проект);
        System.out.printf("Стоимость проектирования: %s руб.%n", money(стоимостьПроектирования));
        System.out.printf("Оценка стоимости строительства: %s руб.%n", money(стоимостьСтроительства));
        System.out.println("Выставленный счёт: " + счет);
        System.out.println("Состав бригады: " + бригада);

        Конструктор копияВедущего = new Конструктор(ведущий);
        System.out.println("Копия конструктора равна оригиналу: " + ведущий.equals(копияВедущего));
        System.out.println("Тип ТЗ: " + тз.getТип());
    }

    static BigDecimal bd(String v) { return new BigDecimal(v); }
    static String money(BigDecimal v) { return v.setScale(2, RoundingMode.HALF_UP).toPlainString(); }
}

abstract class УчастникБюро {
    private String тип, имя, контакт;

    protected УчастникБюро(String тип, String имя, String контакт) {
        this.тип = Objects.requireNonNullElse(тип, "Участник");
        this.имя = Objects.requireNonNullElse(имя, "Без имени");
        this.контакт = Objects.requireNonNullElse(контакт, "");
    }
    protected УчастникБюро(УчастникБюро o) { this(o.тип, o.имя, o.контакт); }

    public String getТип() { return тип; }
    public void setТип(String тип) { this.тип = Objects.requireNonNullElse(тип, "Участник"); }
    public String getИмяИлиНазвание() { return имя; }

    @Override public boolean equals(Object o) {
        return this == o || (o instanceof УчастникБюро u && Objects.equals(тип, u.тип) && Objects.equals(имя, u.имя) && Objects.equals(контакт, u.контакт));
    }
    @Override public int hashCode() { return Objects.hash(тип, имя, контакт); }
    @Override public String toString() { return "[%s] %s (%s)".formatted(тип, имя, контакт); }
}

class Заказчик extends УчастникБюро {
    private final String кодКлиента;
    public Заказчик(String имя, String контакт, String кодКлиента) { super("Заказчик", имя, контакт); this.кодКлиента = кодКлиента; }
    @Override public boolean equals(Object o) { return super.equals(o) && o instanceof Заказчик z && Objects.equals(кодКлиента, z.кодКлиента); }
    @Override public int hashCode() { return Objects.hash(super.hashCode(), кодКлиента); }
    @Override public String toString() { return super.toString() + ", код=" + кодКлиента; }
}

class Конструктор extends УчастникБюро {
    private final BigDecimal ставка;
    private final double k;

    public Конструктор(String фио, String контакт, String спец, BigDecimal ставка, double k) {
        super(спец, фио, контакт); this.ставка = ставка; this.k = k;
    }
    public Конструктор(Конструктор o) { super(o); this.ставка = o.ставка; this.k = o.k; }

    public BigDecimal оценитьВклад(int часов) {
        return ставка.multiply(BigDecimal.valueOf(часов)).multiply(BigDecimal.valueOf(k)).setScale(2, RoundingMode.HALF_UP);
    }
    @Override public boolean equals(Object o) { return super.equals(o) && o instanceof Конструктор c && Double.compare(k, c.k) == 0 && Objects.equals(ставка, c.ставка); }
    @Override public int hashCode() { return Objects.hash(super.hashCode(), ставка, k); }
    @Override public String toString() { return "%s, ставка=%s/ч, k=%.2f".formatted(super.toString(), ставка, k); }
}

abstract class ДокументБюро {
    private final String тип, номер;
    private final LocalDate дата;
    protected ДокументБюро(String тип, String номер, LocalDate дата) { this.тип = тип; this.номер = номер; this.дата = дата; }
    public String getТип() { return тип; }
    @Override public boolean equals(Object o) { return this == o || (o instanceof ДокументБюро d && Objects.equals(тип, d.тип) && Objects.equals(номер, d.номер) && Objects.equals(дата, d.дата)); }
    @Override public int hashCode() { return Objects.hash(тип, номер, дата); }
    @Override public String toString() { return "%s №%s от %s".formatted(тип, номер, дата); }
}

class ТехническоеЗадание extends ДокументБюро {
    private final Заказчик заказчик;
    private final МногоэтажныйДом дом;
    private final String требования;
    private boolean зарегистрировано;

    public ТехническоеЗадание(String номер, LocalDate дата, Заказчик заказчик, МногоэтажныйДом дом, String требования) {
        super("ТЗ на многоэтажный дом", номер, дата); this.заказчик = заказчик; this.дом = дом; this.требования = требования;
    }
    public Заказчик getЗаказчик() { return заказчик; }
    public МногоэтажныйДом getОбъектПроектирования() { return дом; }
    public boolean isЗарегистрировано() { return зарегистрировано; }
    public void отметитьРегистрацию() { зарегистрировано = true; }
    @Override public String toString() { return "%s [зарегистрировано=%s, заказчик=%s, объект=%s]".formatted(super.toString(), зарегистрировано, заказчик.getИмяИлиНазвание(), дом.название()); }
}

class Счет extends ДокументБюро {
    private final Заказчик плательщик;
    private final BigDecimal сумма;
    private final LocalDate срок;
    private boolean оплачен;

    public Счет(String номер, LocalDate дата, Заказчик плательщик, BigDecimal сумма, LocalDate срок) {
        super("Счёт за проектирование", номер, дата); this.плательщик = плательщик; this.сумма = сумма.setScale(2, RoundingMode.HALF_UP); this.срок = срок;
    }
    public void оплатить() { оплачен = true; }
    @Override public String toString() { return "%s, плательщик=%s, сумма=%s руб., до %s, оплачен=%s".formatted(super.toString(), плательщик.getИмяИлиНазвание(), сумма, срок, оплачен); }
}

record МногоэтажныйДом(String название, int этажей, int подъездов, double общаяПлощадьКвМ, String конструктив) {
    @Override public String toString() { return "Многоэтажный жилой дом «%s» (%d эт., %d подъезд., %.1f м², %s)".formatted(название, этажей, подъездов, общаяПлощадьКвМ, конструктив); }
}

class БригадаКонструкторов {
    private final String название;
    private final Конструктор руководитель;
    private final List<Конструктор> участники = new ArrayList<>();

    public БригадаКонструкторов(String название, Конструктор руководитель) { this.название = название; this.руководитель = руководитель; }
    public void добавитьУчастника(Конструктор c) { if (c != null && !участники.contains(c)) участники.add(c); }
    @Override public String toString() { return "Проектно-конструкторская бригада «%s», руководитель=%s, состав=%s".formatted(название, руководитель.getИмяИлиНазвание(), участники); }
}

class ПроектКонструкторскогоБюро {
    private final String шифр;
    private Конструктор ответственный;
    private ТехническоеЗадание тз;
    private Счет счет;
    private БригадаКонструкторов бригада;

    public ПроектКонструкторскогоБюро(String шифр) { this.шифр = шифр; }
    public void зарегистрироватьТЗ(Конструктор к, ТехническоеЗадание тз) {
        this.ответственный = Objects.requireNonNull(к);
        this.тз = Objects.requireNonNull(тз);
        тз.отметитьРегистрацию();
    }
    public BigDecimal рассчитатьСтоимостьСтроительства() {
        проверитьТЗ();
        var дом = тз.getОбъектПроектирования();
        double надбавка = 1.0 + Math.max(0, дом.этажей() - 9) * 0.015;
        return BigDecimal.valueOf(дом.общаяПлощадьКвМ() * 68000 * надбавка).setScale(2, RoundingMode.HALF_UP);
    }
    public BigDecimal рассчитатьСтоимостьПроектирования() { return рассчитатьСтоимостьСтроительства().multiply(BigDecimal.valueOf(0.06)).setScale(2, RoundingMode.HALF_UP); }
    public Счет выставитьСчетЗаПроектирование(String номер, BigDecimal сумма, LocalDate срок) {
        проверитьТЗ();
        return счет = new Счет(номер, LocalDate.now(), тз.getЗаказчик(), сумма, срок);
    }
    public void назначитьБригаду(БригадаКонструкторов бригада) { this.бригада = бригада; }
    private void проверитьТЗ() { if (тз == null || !тз.isЗарегистрировано()) throw new IllegalStateException("ТЗ не зарегистрировано конструктором"); }
    @Override public String toString() { return "Проект [Проект многоэтажного строительства] шифр=%s, ТЗ=%s, ответственный=%s".formatted(шифр, тз, ответственный); }
}