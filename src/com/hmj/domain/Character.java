package com.hmj.domain;

public class Character {
    public String name;
    public int HP;
    public int maxHP;
    public int attack;
    public int defense;

    //空参
    public Character() {}

    //全参
    public Character(String name, int HP, int attack, int defense) {
        this.name = name;
        this.HP = HP;
        this.maxHP = HP;//最大生命值
        this.attack = attack;
        this.defense = defense;
    }

    //判断是否存活
    public boolean isAlive() {
        return HP > 0;
    }

    //恢复血量
    //作用：恢复指定数量的生命值
    //参数：恢复的生命值
    public void recover(int recoverHP) {
        HP += recoverHP;
        if (HP > maxHP) {
            HP = maxHP;
        }
    }

    //受到伤害
    //作用：接受攻击
    //参数：攻击力
    public void beAttacked(int attack) {
        HP -= attack;
        if (HP < 0) {
            HP = 0;
        }
    }

    //展示人物的属性
    public String show() {
      return "名称：" + name + "\n" +
              "生命值：" + HP + "/" + maxHP + "\n" +
              "攻击力：" + attack + "\n" +
              "防御力：" + defense;
    }


}
