package com.hmj.ui;

import com.hmj.domain.EnemyCharacter;
import com.hmj.domain.HeroCharacter;

import java.util.ArrayList;
import java.util.Scanner;

public class FightingGame {
    private Scanner scanner = new Scanner(System.in);

    public void gameStart(String username) {
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("    🎮 " + username + "欢迎来到文字格斗游戏 🎮   ");
        System.out.println("╚════════════════════════════════════════╝");

        HeroCharacter player = createPlayerCharacter(username);
        
        System.out.println("角色创建成功！");
        System.out.println("🌟 初始属性: " + player.name + " [HP: " + player.HP + "/" + player.maxHP + ", ATK: " + player.attack + ", DEF: " + player.defense + "]");
        System.out.println("🌟 拥有技能: 普通攻击, 强力一击, 生命汲取");

        ArrayList<EnemyCharacter> enemies = new ArrayList<>();
        enemies.add(new EnemyCharacter("初级战士", 80, 15, 10, "猛击"));
        enemies.add(new EnemyCharacter("敏捷刺客", 60, 20, 5, "快速攻击"));
        enemies.add(new EnemyCharacter("重装坦克", 120, 10, 20, "防御姿态"));
        enemies.add(new EnemyCharacter("神秘法师", 70, 25, 8, "火球术"));

        int wins = 0;
        int battleCount = 1;

        while(player.isAlive()) {
            System.out.println("\n═══════════════════════════════════════");
            System.out.println("⚔️ 第 " + battleCount + " 场战斗开始！对手: " + getRandomEnemy(enemies).name);
            System.out.println("═══════════════════════════════════════");

            if(wins > 0) {
                for(EnemyCharacter enemy : enemies) {
                    enemy.maxHP += 10;
                    enemy.HP = enemy.maxHP;
                    enemy.attack += 3;
                    enemy.defense += 2;
                    enemy.defending = false;
                }
            }

            EnemyCharacter enemy = getRandomEnemy(enemies);
            enemy.HP = enemy.maxHP;
            enemy.defending = false;

            boolean battleResult = startBattle(player, enemy);

            if(battleResult) {
                wins++;
                int recoverHP = 20 + (int)(Math.random() * 21);
                player.recover(recoverHP);
                System.out.println("🎉 你击败了 " + enemy.name + "！");
                System.out.println("💚 战斗结束！你恢复了 " + recoverHP + " 点生命值");
                
                if(wins % 3 == 0) {
                    player.maxHP += 30;
                    player.HP = player.maxHP;
                    player.attack += 5;
                    player.defense += 3;
                    System.out.println("📈 恭喜！每3胜获得属性提升！HP+30, ATK+5, DEF+3");
                }
                
                System.out.println("🏆 当前胜场: " + wins);
                System.out.println("═══════════════════════════════════════");
                System.out.print("继续下一场战斗？(y/n): ");
                String choice = scanner.next();
                if(!choice.equalsIgnoreCase("y")) {
                    System.out.println("游戏结束！最终胜场: " + wins);
                    break;
                }
            } else {
                System.out.println("💀 你被 " + enemy.name + " 击败了！");
                System.out.println("游戏结束！最终胜场: " + wins);
                break;
            }
            battleCount++;
        }
    }

    private EnemyCharacter getRandomEnemy(ArrayList<EnemyCharacter> enemies) {
        int index = (int)(Math.random() * enemies.size());
        return enemies.get(index);
    }

    private boolean startBattle(HeroCharacter player, EnemyCharacter enemy) {
        int round = 1;
        
        while(player.isAlive() && enemy.isAlive()) {
            System.out.println("\n---------------------------------------");
            System.out.println("⚔️ 第 " + round + " 回合开始！");
            displayHealthBar(player, enemy);
            
            playerTurn(player, enemy);
            
            if(!enemy.isAlive()) {
                return true;
            }
            
            enemyTurn(player, enemy);
            
            if(!player.isAlive()) {
                return false;
            }
            
            round++;
        }
        return player.isAlive();
    }

    private void displayHealthBar(HeroCharacter player, EnemyCharacter enemy) {
        String playerBar = getHealthBar(player.HP, player.maxHP);
        String enemyBar = getHealthBar(enemy.HP, enemy.maxHP);
        System.out.println(player.name + ": [" + playerBar + "] " + player.HP + "/" + player.maxHP + " HP");
        System.out.println(enemy.name + ": [" + enemyBar + "] " + enemy.HP + "/" + enemy.maxHP + " HP");
    }

    private String getHealthBar(int currentHP, int maxHP) {
        int barLength = 20;
        int filledLength = (int)((double)currentHP / maxHP * barLength);
        StringBuilder bar = new StringBuilder();
        for(int i = 0; i < filledLength; i++) {
            bar.append("█");
        }
        for(int i = filledLength; i < barLength; i++) {
            bar.append(" ");
        }
        return bar.toString();
    }

    private void playerTurn(HeroCharacter player, EnemyCharacter enemy) {
        System.out.println("===== 你的回合 =====");
        System.out.println("1. 普通攻击");
        System.out.println("2. 强力一击 (消耗10HP)");
        System.out.println("3. 生命汲取 (消耗10HP，恢复生命)");
        
        int choice;
        while(true) {
            System.out.print("选择行动 (1-3): ");
            try {
                choice = scanner.nextInt();
                if(choice >= 1 && choice <= 3) {
                    break;
                } else {
                    System.out.println("请输入1-3之间的数字！");
                }
            } catch(Exception e) {
                System.out.println("请输入有效的数字！");
                scanner.next();
            }
        }

        switch(choice) {
            case 1:
                normalAttack(player, enemy);
                break;
            case 2:
                powerStrike(player, enemy);
                break;
            case 3:
                lifeDrain(player);
                break;
        }
    }

    private void normalAttack(HeroCharacter player, EnemyCharacter enemy) {
        int damage = calculateDamage(player.attack, enemy.defense);
        enemy.beAttacked(damage);
        System.out.println("⚔️ 你对 " + enemy.name + " 使用了普通攻击，造成 " + damage + " 点伤害！");
    }

    private void powerStrike(HeroCharacter player, EnemyCharacter enemy) {
        if(player.HP <= 10) {
            System.out.println("生命值不足，无法使用强力一击！改为普通攻击。");
            normalAttack(player, enemy);
            return;
        }
        player.HP -= 10;
        int damage = calculateDamage((int)(player.attack * 1.8), enemy.defense);
        enemy.beAttacked(damage);
        System.out.println("💥 消耗10HP，你对 " + enemy.name + " 使用了强力一击，造成 " + damage + " 点伤害！");
    }

    private void lifeDrain(HeroCharacter player) {
        if(player.HP <= 10) {
            System.out.println("生命值不足，无法使用生命汲取！");
            return;
        }
        player.HP -= 10;
        int recover = (int)(Math.random() * 21);
        player.recover(recover);
        System.out.println("💚 消耗10HP，你使用了生命汲取，恢复了 " + recover + " 点生命值！");
    }

    private void enemyTurn(HeroCharacter player, EnemyCharacter enemy) {
        System.out.println("===== " + enemy.name + " 的回合 =====");
        
        if(Math.random() < 0.5) {
            enemyNormalAttack(player, enemy);
        } else {
            enemySkillAttack(player, enemy);
        }
    }

    private void enemyNormalAttack(HeroCharacter player, EnemyCharacter enemy) {
        int damage = calculateDamage(enemy.attack, player.defense);
        player.beAttacked(damage);
        System.out.println("⚔️ " + enemy.name + " 对你使用了普通攻击，造成 " + damage + " 点伤害！");
    }

    private void enemySkillAttack(HeroCharacter player, EnemyCharacter enemy) {
        switch(enemy.skill) {
            case "猛击":
                int damage = calculateDamage((int)(enemy.attack * 1.5), player.defense);
                player.beAttacked(damage);
                System.out.println("💥 " + enemy.name + " 对你使用了猛击，造成 " + damage + " 点伤害！");
                break;
            case "快速攻击":
                int damage1 = calculateDamage((int)(enemy.attack * 0.5), player.defense);
                int damage2 = calculateDamage((int)(enemy.attack * 0.5), player.defense);
                player.beAttacked(damage1);
                player.beAttacked(damage2);
                System.out.println("💥 " + enemy.name + " 对你使用了快速攻击，造成 " + (damage1 + damage2) + " 点伤害！");
                break;
            case "防御姿态":
                enemy.defending = true;
                System.out.println("🛡️ " + enemy.name + " 使用了防御姿态，下回合伤害减半！");
                break;
            case "火球术":
                int fireDamage = calculateDamage((int)(enemy.attack * 1.8), player.defense);
                player.beAttacked(fireDamage);
                System.out.println("🔥 " + enemy.name + " 对你使用了火球术，造成 " + fireDamage + " 点伤害！");
                break;
        }
    }

    private int calculateDamage(int attack, int defense) {
        int damage = attack - defense;
        return damage > 0 ? damage : 1;
    }

    public HeroCharacter createPlayerCharacter(String username) {
        System.out.println("创建你的角色:");
        System.out.println("您的角色名为: " + username);
        System.out.println("请分配属性点 (共20点):");
        System.out.println("1. 生命值 (每点+10 HP)");
        System.out.println("2. 攻击力 (每点+2 ATK)");
        System.out.println("3. 防御力 (每点+1 DEF)");

        int totalPoints = 20;
        int usedPoints = 0;
        int[] points = new int[3];
        String[] attrs = {"生命值", "攻击力", "防御力"};

        for(int i = 0; i < 3; i++) {
            while(true) {
                System.out.print("分配点数到 " + attrs[i] + " (剩余点数: " + (totalPoints - usedPoints) + "): ");
                try {
                    points[i] = scanner.nextInt();
                    if(points[i] >= 0 && points[i] <= (totalPoints - usedPoints)) {
                        usedPoints += points[i];
                        break;
                    } else {
                        System.out.println("点数分配无效，请重新输入！");
                    }
                } catch(Exception e) {
                    System.out.println("请输入有效的数字！");
                    scanner.next();
                }
            }
        }

        int maxHP = 100 + points[0] * 10;
        int attack = 10 + points[1] * 2;
        int defense = points[2] * 1;

        HeroCharacter hero = new HeroCharacter(username, maxHP, attack, defense);

        hero.skillList.add("普通攻击");
        hero.skillList.add("强力一击");
        hero.skillList.add("生命汲取");

        return hero;
    }
}
