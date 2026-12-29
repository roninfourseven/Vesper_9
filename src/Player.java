public class Player {
    public static final int DEFAULT_MAX_HP = 34;
    public static final int BASE_AC = 12;
    public static final int BASE_INITIATIVE_BONUS = 2;
    public static final int UNARMED_ATTACK_BONUS = 3;
    public static final int UNARMED_DICE_COUNT = 1;
    public static final int UNARMED_DICE_SIDES = 4;
    public static final int UNARMED_DAMAGE_BONUS = 1;

    private int maxHp;
    private int hp;
    private Item equippedWeapon;
    private Item equippedArmor;
    private boolean defending;
    private int bleedTurns;

    public Player() {
        this.maxHp = DEFAULT_MAX_HP;
        this.hp = DEFAULT_MAX_HP;
        this.equippedWeapon = null;
        this.equippedArmor = null;
        this.defending = false;
        this.bleedTurns = 0;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = Math.max(0, Math.min(maxHp, hp));
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public void takeDamage(int amount) {
        if (amount > 0) {
            hp = Math.max(0, hp - amount);
        }
    }

    public int heal(int amount) {
        if (amount <= 0) {
            return 0;
        }
        int before = hp;
        hp = Math.min(maxHp, hp + amount);
        return hp - before;
    }

    public Item getEquippedWeapon() {
        return equippedWeapon;
    }

    public void setEquippedWeapon(Item weapon) {
        this.equippedWeapon = weapon;
    }

    public Item getEquippedArmor() {
        return equippedArmor;
    }

    public void setEquippedArmor(Item armor) {
        this.equippedArmor = armor;
    }

    public boolean isDefending() {
        return defending;
    }

    public void setDefending(boolean defending) {
        this.defending = defending;
    }

    public int getBleedTurns() {
        return bleedTurns;
    }

    public void setBleedTurns(int bleedTurns) {
        this.bleedTurns = Math.max(0, bleedTurns);
    }

    public int getBaseArmorClass() {
        return BASE_AC + (equippedArmor != null ? equippedArmor.getArmorBonus() : 0);
    }

    public int getEffectiveArmorClass() {
        return getBaseArmorClass() + (defending ? 3 : 0);
    }

    public int getAttackBonus() {
        return equippedWeapon != null ? equippedWeapon.getAttackBonus() : UNARMED_ATTACK_BONUS;
    }

    public int getDamageDiceCount() {
        return equippedWeapon != null ? equippedWeapon.getDiceCount() : UNARMED_DICE_COUNT;
    }

    public int getDamageDiceSides() {
        return equippedWeapon != null ? equippedWeapon.getDiceSides() : UNARMED_DICE_SIDES;
    }

    public int getDamageBonus() {
        return equippedWeapon != null ? equippedWeapon.getFlatBonus() : UNARMED_DAMAGE_BONUS;
    }

    public String getWeaponLabel() {
        if (equippedWeapon != null) {
            return equippedWeapon.getName() + " (" + equippedWeapon.getDamageFormula()
                    + ", +" + equippedWeapon.getAttackBonus() + " to hit)";
        }
        return "Improvised Cryo-Pipe (1d4+1, +3 to hit)";
    }

    public String getArmorLabel() {
        if (equippedArmor != null) {
            return equippedArmor.getName() + " (AC " + getBaseArmorClass() + ")";
        }
        return "Standard Cryo-Suit (AC " + BASE_AC + ")";
    }
}
