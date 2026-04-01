package com.hmj.domain;

import java.util.ArrayList;

//我方的人物角色
public class HeroCharacter extends  Character{
    public ArrayList<String> skillList;

    //空参构造
    public HeroCharacter() {
        super();
        skillList = new ArrayList<String>();
    }

    //带参构造
    public HeroCharacter(String name,  int HP, int attack, int defense) {
        super(name, HP, attack, defense);
        skillList = new ArrayList<String>();
    }

    //行为：用来遍历技能列表


    public String showSkill() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < skillList.size(); i++) {
            sb.append(i + 1).append(".").append(skillList.get(i)).append("\n");
        }
        return sb.toString();
    }
}
