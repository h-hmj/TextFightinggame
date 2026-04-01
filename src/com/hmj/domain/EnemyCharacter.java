package com.hmj.domain;

public class EnemyCharacter extends  Character{
    public String skill;
    public boolean defending;//当前人物游戏是否拥有减少伤害的状态

    //空参构造
    public EnemyCharacter() {
        super();
    }

    //带参构造
    public EnemyCharacter(String name, int HP, int attack, int defense, String skill) {
        super(name, HP, attack, defense);
        this.skill = skill;
    }

    //重写受到伤害的方法
    @Override

    public void beAttacked(int attack) {
        if (defending) {
            //当前人物游戏是否拥有减少伤害的状态
            System.out.println("当前敌人正在使用技能：" + skill);
            attack = attack / 2;
            defending = false;
        }
        super.beAttacked(attack);//调用父类的方法
    }
}
