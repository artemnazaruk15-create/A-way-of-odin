package wayofodin.spears;

import net.minecraftforge.common.config.Config;

@Config(modid = SpearsMod.MODID)
public class SpearConfig {
    @Config.Comment("Урон броска")
    public static double woodenThrowDamage = 7.0, charredThrowDamage = 10.0;
    @Config.Comment("Шанс поломки при броске (0..1)")
    public static double woodenThrowBreak = 0.45, charredThrowBreak = 0.25;
    @Config.Comment("Урон в ближнем бою")
    public static double woodenMeleeDamage = 3.5, charredMeleeDamage = 5.0;
    @Config.Comment("Шанс поломки при ударе (0..1)")
    public static double woodenMeleeBreak = 0.20, charredMeleeBreak = 0.10;
    @Config.Comment("Скорость атаки (ударов в секунду)")
    public static double attackSpeed = 1.3;
    @Config.Comment("Дальность удара в блоках (ваниль 3). Сервер не примет больше 6")
    public static double meleeReach = 4.5;
    @Config.Comment("Во сколько раз броня цели сильнее против копий")
    public static double armorMultiplier = 2.0;

    @Config.Comment("Тиков до полного замаха")
    public static int chargeTicks = 15;
    @Config.Comment("Скорость полёта при полном замахе (стрела из лука = 3.0)")
    public static double velocity = 1.8;
    @Config.Comment("Падение за тик (стрела = 0.05). Больше = круче дуга")
    public static double gravity = 0.07;
    @Config.Comment("Разброс")
    public static double inaccuracy = 1.0;

    @Config.Comment("3 лицо: угол руки при замахе (-180 = прямо вверх)")
    public static double armAngle = -160.0;
    @Config.Comment("3 лицо: на сколько градусов нос копья задран вверх")
    public static double spearTilt = 10.0;
    @Config.Comment("1 лицо: доворот копья при замахе, градусы")
    public static double firstPersonRotation = -15.0;
    @Config.Comment("1 лицо: сдвиг вверх и на себя, в блоках")
    public static double firstPersonUp = 0.3, firstPersonBack = 0.2;
}
