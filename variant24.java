package designbureau;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Main {
    public static void main(String[] args) {
        // 1. Участники бюро
        Заказчик заказчик = new Заказчик(
                "ООО «СеверСтрой»",
                "zakaz@severstroy.ru",
                "CUST-01"
        );

        Конструктор ведущий = new Конструктор(
                "Иванов Алексей Сергеевич",
                "ivanov@kb.ru",
                "ГИП / Конструктор",
                new BigDecimal("4500.00"),
                1.35
        );
        Конструктор железобетонщик = new Конструктор(
                "Петрова Мария Олеговна",
                "petrova@kb.ru",
                "Конструктор КЖ",
                new BigDecimal("3200.00"),
                1.15
        );
        Конструктор инженерРасчетов = new Конструктор(
                "Сидоров Дмитрий Игоревич",
                "sidorov@kb.ru",
                "Инженер-расчётчик",
                new BigDecimal("2900.00"),
                1.0
        );

        // 2. Многоэтажный дом и ТЗ
        МногоэтажныйДом дом = new МногоэтажныйДом(
                "ЖК «Горизонт», корпус 2",
                18,
                3,
                14800.0,
                "Монолитный железобетон"
        );

        ТехническоеЗадание тз = new ТехническоеЗадание(
                "TZ-2026-024",
                LocalDate.now(),
                заказчик,
                дом,
                "Сейсмичность до 6 баллов, подземный паркинг, энергоэффективность B+"
        );

        // 3. Регистрация ТЗ, расчёт стоимости, счёт и бригада
        ПроектКонструкторскогоБюро проект = new ПроектКонструкторскогоБюро("PRJ-24");
        проект.зарегистрироватьТЗ(ведущий, тз);

        BigDecimal стоимостьПроектирования = проект.рассчитатьСтоимостьПроектирования();
        BigDecimal стоимостьСтроительства = проект.рассчитатьСтоимостьСтроительства();

        Счет счетЗаПроектирование = проект.выставитьСчетЗаПроектирование(
                "INV-2026-024",
                стоимостьПроектирования,
                LocalDate.now().plusDays(14)
        );

        БригадаКонструкторов бригада = new БригадаКонструкторов("Бригада №24", ведущий);
        бригада.добавитьУчастника(ведущий);
        бригада.добавитьУчастника(железобетонщик);
        бригада.добавитьУчастника(инженерРасчетов);
        проект.назначитьБригаду(бригада);

        // 4. Вывод результатов в консоль
        System.out.println("=== СИСТЕМА «КОНСТРУКТОРСКОЕ БЮРО» ===");
        System.out.println(проект);
        System.out.printf("Стоимость проектирования: %s руб.%n", formatMoney(стоимостьПроектирования));
        System.out.printf("Оценка стоимости строительства: %s руб.%n", formatMoney(стоимостьСтроительства));
        System.out.println("Выставленный счёт: " + счетЗаПроектирование);
        System.out.println("Состав бригады: " + бригада);

        // Проверка equals() и getТип()/setТип()
        Конструктор копияВедущего = new Конструктор(ведущий);
        System.out.println("Копия конструктора равна оригиналу: " + ведущий.equals(копияВедущего));
        System.out.println("Тип ТЗ: " + тз.getТип());
    }

    private static String formatMoney(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}

// --- Иерархия участников ---

abstract class УчастникБюро {
    private String тип;
    private String имяИлиНазвание;
    private String контакт;

    protected УчастникБюро(String тип, String имяИлиНазвание, String контакт) {
        this.тип = Objects.requireNonNullElse(тип, "Участник");
        this.имяИлиНазвание = Objects.requireNonNullElse(имяИлиНазвание, "Без имени");
        this.контакт = Objects.requireNonNullElse(контакт, "");
    }

    protected УчастникБюро(УчастникБюро other) {
        this(other.тип, other.имяИлиНазвание, other.контакт);
    }

    public String getТип() {
        return тип;
    }

    public void setТип(String тип) {
        this.тип = Objects.requireNonNullElse(тип, "Участник");
    }

    public String getИмяИлиНазвание() {
        return имяИлиНазвание;
    }

    public void setИмяИлиНазвание(String имяИлиНазвание) {
        this.имяИлиНазвание = имяИлиНазвание;
    }

    public String getКонтакт() {
        return контакт;
    }

    public void setКонтакт(String контакт) {
        this.контакт = контакт;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof УчастникБюро that)) return false;
        return Objects.equals(тип, that.тип)
                && Objects.equals(имяИлиНазвание, that.имяИлиНазвание)
                && Objects.equals(контакт, that.контакт);
    }

    @Override
    public int hashCode() {
        return Objects.hash(тип, имяИлиНазвание, контакт);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s)", тип, имяИлиНазвание, контакт);
    }
}

class Заказчик extends УчастникБюро {
    private String кодКлиента;

    public Заказчик(String имяИлиНазвание, String контакт, String кодКлиента) {
        super("Заказчик", имяИлиНазвание, контакт);
        this.кодКлиента = кодКлиента;
    }

    public Заказчик(Заказчик other) {
        super(other);
        this.кодКлиента = other.кодКлиента;
    }

    public String getКодКлиента() {
        return кодКлиента;
    }

    public void setКодКлиента(String кодКлиента) {
        this.кодКлиента = кодКлиента;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Заказчик заказчик)) return false;
        return super.equals(o) && Objects.equals(кодКлиента, заказчик.кодКлиента);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), кодКлиента);
    }

    @Override
    public String toString() {
        return super.toString() + ", код=" + кодКлиента;
    }
}

class Конструктор extends УчастникБюро {
    private BigDecimal ставкаЗаЧас;
    private double коэффициентСложности;

    public Конструктор(String фио, String контакт, String специализация,
                       BigDecimal ставкаЗаЧас, double коэффициентСложности) {
        super( специализация, фио, контакт );
        this.ставкаЗаЧас = ставкаЗаЧас;
        this.коэффициентСложности = коэффициентСложности;
    }

    public Конструктор(Конструктор other) {
        super(other);
        this.ставкаЗаЧас = other.ставкаЗаЧас;
        this.коэффициентСложности = other.коэффициентСложности;
    }

    public BigDecimal getСтавкаЗаЧас() {
        return ставкаЗаЧас;
    }

    public void setСтавкаЗаЧас(BigDecimal ставкаЗаЧас) {
        this.ставкаЗаЧас = ставкаЗаЧас;
    }

    public double getКоэффициентСложности() {
        return коэффициентСложности;
    }

    public void setКоэффициентСложности(double коэффициентСложности) {
        this.коэффициентСложности = коэффициентСложности;
    }

    public BigDecimal оценитьВклад(int часов) {
        return ставкаЗаЧас
                .multiply(BigDecimal.valueOf(часов))
                .multiply(BigDecimal.valueOf(коэффициентСложности))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Конструктор that)) return false;
        return super.equals(o)
                && Double.compare(коэффициентСложности, that.коэффициентСложности) == 0
                && Objects.equals(ставкаЗаЧас, that.ставкаЗаЧас);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), ставкаЗаЧас, коэффициентСложности);
    }

    @Override
    public String toString() {
        return String.format("%s, ставка=%s/ч, k=%.2f", super.toString(), ставкаЗаЧас, коэффициентСложности);
    }
}

// --- Иерархия документов ---

abstract class ДокументБюро {
    private String тип;
    private String номер;
    private LocalDate дата;

    protected ДокументБюро(String тип, String номер, LocalDate дата) {
        this.тип = тип;
        this.номер = номер;
        this.дата = дата;
    }

    public String getТип() {
        return тип;
    }

    public void setТип(String тип) {
        this.тип = тип;
    }

    public String getНомер() {
        return номер;
    }

    public void setНомер(String номер) {
        this.номер = номер;
    }

    public LocalDate getДата() {
        return дата;
    }

    public void setДата(LocalDate дата) {
        this.дата = дата;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ДокументБюро that)) return false;
        return Objects.equals(тип, that.тип)
                && Objects.equals(номер, that.номер)
                && Objects.equals(дата, that.дата);
    }

    @Override
    public int hashCode() {
        return Objects.hash(тип, номер, дата);
    }

    @Override
    public String toString() {
        return String.format("%s №%s от %s", тип, номер, дата);
    }
}

class ТехническоеЗадание extends ДокументБюро {
    private Заказчик заказчик;
    private МногоэтажныйДом объектПроектирования;
    private String требования;
    private boolean зарегистрировано;

    public ТехническоеЗадание(String номер, LocalDate дата, Заказчик заказчик,
                              МногоэтажныйДом объектПроектирования, String требования) {
        super("ТЗ на многоэтажный дом", номер, дата);
        this.заказчик = заказчик;
        this.объектПроектирования = объектПроектирования;
        this.требования = требования;
    }

    public Заказчик getЗаказчик() {
        return заказчик;
    }

    public МногоэтажныйДом getОбъектПроектирования() {
        return объектПроектирования;
    }

    public String getТребования() {
        return требования;
    }

    public boolean isЗарегистрировано() {
        return зарегистрировано;
    }

    public void отметитьРегистрацию() {
        this.зарегистрировано = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ТехническоеЗадание that)) return false;
        return super.equals(o)
                && зарегистрировано == that.зарегистрировано
                && Objects.equals(заказчик, that.заказчик)
                && Objects.equals(объектПроектирования, that.объектПроектирования)
                && Objects.equals(требования, that.требования);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), заказчик, объектПроектирования, требования, зарегистрировано);
    }

    @Override
    public String toString() {
        return String.format("%s [зарегистрировано=%s, заказчик=%s, объект=%s]",
                super.toString(), зарегистрировано, заказчик.getИмяИлиНазвание(), объектПроектирования.getНазвание());
    }
}

class Счет extends ДокументБюро {
    private Заказчик плательщик;
    private BigDecimal сумма;
    private LocalDate срокОплаты;
    private boolean оплачен;

    public Счет(String номер, LocalDate дата, Заказчик плательщик, BigDecimal сумма, LocalDate срокОплаты) {
        super("Счёт за проектирование", номер, дата);
        this.плательщик = плательщик;
        this.сумма = сумма.setScale(2, RoundingMode.HALF_UP);
        this.срокОплаты = срокОплаты;
    }

    public BigDecimal getСумма() {
        return сумма;
    }

    public boolean isОплачен() {
        return оплачен;
    }

    public void оплатить() {
        this.оплачен = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Счет счет)) return false;
        return super.equals(o)
                && оплачен == счет.оплачен
                && Objects.equals(плательщик, счет.плательщик)
                && Objects.equals(сумма, счет.сумма)
                && Objects.equals(срокОплаты, счет.срокОплаты);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), плательщик, сумма, срокОплаты, оплачен);
    }

    @Override
    public String toString() {
        return String.format("%s, плательщик=%s, сумма=%s руб., до %s, оплачен=%s",
                super.toString(), плательщик.getИмяИлиНазвание(), сумма, срокОплаты, оплачен);
    }
}

// --- Доменные сущности ---

class МногоэтажныйДом {
    private String тип;
    private String название;
    private int этажей;
    private int подъездов;
    private double общаяПлощадьКвМ;
    private String конструктив;

    public МногоэтажныйДом(String название, int этажей, int подъездов,
                           double общаяПлощадьКвМ, String конструктив) {
        this.тип = "Многоэтажный жилой дом";
        this.название = название;
        this.этажей = этажей;
        this.подъездов = подъездов;
        this.общаяПлощадьКвМ = общаяПлощадьКвМ;
        this.конструктив = конструктив;
    }

    public String getТип() {
        return тип;
    }

    public void setТип(String тип) {
        this.тип = тип;
    }

    public String getНазвание() {
        return название;
    }

    public int getЭтажей() {
        return этажей;
    }

    public double getОбщаяПлощадьКвМ() {
        return общаяПлощадьКвМ;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof МногоэтажныйДом that)) return false;
        return этажей == that.этажей
                && подъездов == that.подъездов
                && Double.compare(общаяПлощадьКвМ, that.общаяПлощадьКвМ) == 0
                && Objects.equals(тип, that.тип)
                && Objects.equals(название, that.название)
                && Objects.equals(конструктив, that.конструктив);
    }

    @Override
    public int hashCode() {
        return Objects.hash(тип, название, этажей, подъездов, общаяПлощадьКвМ, конструктив);
    }

    @Override
    public String toString() {
        return String.format("%s «%s» (%d эт., %d подъезд., %.1f м², %s)",
                тип, название, этажей, подъездов, общаяПлощадьКвМ, конструктив);
    }
}

class БригадаКонструкторов {
    private String тип;
    private String название;
    private Конструктор руководитель;
    private final List<Конструктор> участники = new ArrayList<>();

    public БригадаКонструкторов(String название, Конструктор руководитель) {
        this.тип = "Проектно-конструкторская бригада";
        this.название = название;
        this.руководитель = руководитель;
    }

    public String getТип() {
        return тип;
    }

    public void setТип(String тип) {
        this.тип = тип;
    }

    public void добавитьУчастника(Конструктор конструктор) {
        if (конструктор != null && !участники.contains(конструктор)) {
            участники.add(конструктор);
        }
    }

    public List<Конструктор> getУчастники() {
        return Collections.unmodifiableList(участники);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof БригадаКонструкторов that)) return false;
        return Objects.equals(тип, that.тип)
                && Objects.equals(название, that.название)
                && Objects.equals(руководитель, that.руководитель)
                && Objects.equals(участники, that.участники);
    }

    @Override
    public int hashCode() {
        return Objects.hash(тип, название, руководитель, участники);
    }

    @Override
    public String toString() {
        return String.format("%s «%s», руководитель=%s, состав=%s",
                тип, название, руководитель.getИмяИлиНазвание(), участники);
    }
}

class ПроектКонструкторскогоБюро {
    private String тип;
    private String шифр;
    private ТехническоеЗадание тз;
    private Конструктор ответственныйКонструктор;
    private Счет счетЗаПроектирование;
    private БригадаКонструкторов бригада;

    public ПроектКонструкторскогоБюро(String шифр) {
        this.тип = "Проект многоэтажного строительства";
        this.шифр = шифр;
    }

    public String getТип() {
        return тип;
    }

    public void setТип(String тип) {
        this.тип = тип;
    }

    public void зарегистрироватьТЗ(Конструктор конструктор, ТехническоеЗадание тз) {
        this.ответственныйКонструктор = Objects.requireNonNull(конструктор);
        this.тз = Objects.requireNonNull(тз);
        this.тз.отметитьРегистрацию();
    }

    public BigDecimal рассчитатьСтоимостьСтроительства() {
        проверитьТЗ();
        МногоэтажныйДом дом = тз.getОбъектПроектирования();
        BigDecimal базоваяЗаМетр = BigDecimal.valueOf(68000);
        BigDecimal надбавкаЗаЭтажность = BigDecimal.ONE.add(BigDecimal.valueOf(Math.max(0, дом.getЭтажей() - 9) * 0.015));
        return BigDecimal.valueOf(дом.getОбщаяПлощадьКвМ())
                .multiply(базоваяЗаМетр)
                .multiply(надбавкаЗаЭтажность)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal рассчитатьСтоимостьПроектирования() {
        return рассчитатьСтоимостьСтроительства()
                .multiply(BigDecimal.valueOf(0.06))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Счет выставитьСчетЗаПроектирование(String номерСчета, BigDecimal сумма, LocalDate срокОплаты) {
        проверитьТЗ();
        this.счетЗаПроектирование = new Счет(номерСчета, LocalDate.now(), тз.getЗаказчик(), сумма, срокОплаты);
        return this.счетЗаПроектирование;
    }

    public void назначитьБригаду(БригадаКонструкторов бригада) {
        this.бригада = бригада;
    }

    private void проверитьТЗ() {
        if (тз == null || !тз.isЗарегистрировано()) {
            throw new IllegalStateException("ТЗ не зарегистрировано конструктором");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ПроектКонструкторскогоБюро that)) return false;
        return Objects.equals(тип, that.тип)
                && Objects.equals(шифр, that.шифр)
                && Objects.equals(тз, that.тз);
    }

    @Override
    public int hashCode() {
        return Objects.hash(тип, шифр, тз);
    }

    @Override
    public String toString() {
        return String.format("Проект [%s] шифр=%s, ТЗ=%s, ответственный=%s",
                тип, шифр, тз, ответственныйКонструктор);
    }
}