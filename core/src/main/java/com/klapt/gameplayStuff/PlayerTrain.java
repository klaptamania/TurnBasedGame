package com.klapt.gameplayStuff;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.klapt.entity.Entity;
import com.klapt.entity.EntityBehavior;
import com.klapt.entity.EntityTexture;
import com.klapt.entity.Player;
import com.klapt.equipment.Item;
import com.klapt.factory.EntityFactory;
import com.klapt.main.Main;
import com.klapt.main.screen.GameScreen;
import com.klapt.manager.MoveManager;
import com.klapt.model.TrainingStuff;
import com.klapt.rendering.EntityRenderer;
import com.klapt.skill.Skill;
import com.klapt.utilityTool.Pattern;
import lombok.Setter;

public class PlayerTrain{
    //Out
    Entity trainee;
    GameplayHolder gh;
    Stage stage;

    //UI Holder
    Table rootTable;
    Button[] actionButton = new Button[4];
    Table actionTable, trainingTable, shopTable, adventureTable, inventoryTable;
    Stack centerStack;

    //Stats Training
    TrainingStuff[] stuffs = new TrainingStuff[5];
    Label[] statsLabel = new Label[5];
    String[] statsString = new String[5];
    Button[] lesson = new Button[5];
    Texture[] bgTexture = new Texture[2];
    int textureIndex = 0;

    Table skillTraining;
    Label[] moveInfo = new Label[3];

    //Inventory
    Table itemInvenTable, equipment;
    Stack characterStack;

    //Shop

    //Adventure
    Button[] adventureButton = new Button[3];

    //Gameplay process
    int process = 100;
    Label processLabel;
    @Setter
    boolean visible = true;

    public PlayerTrain(Entity trainee, GameplayHolder gh){
        this.trainee = trainee;
        this.gh = gh;
        this.stage = gh.getStage();

        bgTexture[0] = Main.getAm().getTexture("[BG]Edgarth");
        bgTexture[1] = Main.getAm().getTexture("[UI]Training");

        createTrainingStuff();
        uiBuild();
    }

    //============================UI LAYOUT=========================================//

    private void uiBuild(){
        //Root
        rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.setTouchable(Touchable.childrenOnly);

        //Header
        Table topBar = new Table();
        processLabel = new Label("Process: " + process, Main.getAm().getSkin());
        processLabel.setAlignment(Align.center);
        topBar.add(processLabel).padTop(3f).padBottom(4f);

        //Center
        centerStack = new Stack();
        centerStack.setVisible(true);
        centerStack.setTouchable(Touchable.childrenOnly);

        inventoryTable = createInventoryPanel();
        trainingTable = createTrainingPanel();
        adventureTable = createAdventurePanel();
        shopTable = createShopPanel();

        centerStack.add(trainingTable);
        centerStack.add(adventureTable);
        centerStack.add(shopTable);
        centerStack.add(inventoryTable);


        //Bottom

        actionTable = createActionTable();

        //Added to stage
        rootTable.add(topBar).growX().row();
        rootTable.add(centerStack).size(336f, 460f).expandY().center().row();
        rootTable.add(actionTable).growX().padBottom(10f).row();

        stage.addActor(rootTable);
    }

    private Table createSmallTable(String name){
        Table panel = new Table();
        panel.setVisible(false);
        panel.setName(name);
        panel.setTouchable(Touchable.childrenOnly);
        panel.pad(22f, 20f, 22f, 20f);
        panel.top();

        return panel;
    }

    private Table createInventoryPanel(){
        Table panel = createSmallTable("InventoryTable");
        characterStack = EntityRenderer.getAllTexture(trainee);
        panel.add(characterStack).size(GameScreen.imageTile * 2,GameScreen.imageTile * 2).padLeft(-30);
        equipment = new Table();
        panel.add(equipment).row();

        itemInvenTable = new Table();
        itemInvenTable.top().left();
        itemInvenTable.defaults().padBottom(8f).left();

        refresh();

        ScrollPane scrollPane = new ScrollPane(itemInvenTable, Main.getAm().getSkin());
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setOverscroll(false, false);

        panel.add(scrollPane).size(300,200).expandX().expandY().colspan(2);

        return panel;
    }

    private void refresh(){
        // ============= Inventory ============ //
        // Stack
        characterStack.clearChildren();
        characterStack.add(EntityRenderer.getAllTexture(trainee));
        if(trainingTable != null){
            Stack stack = trainingTable.findActor("Entity");
            stack.clearChildren();
            stack.add(EntityRenderer.getAllTexture(trainee));
        }
        // Equipment
        equipment.clearChildren();

        Stack weaponStack = new Stack();
        weaponStack.add(new Image(Main.getAm().getTexture("[Button]NonEquip")));
        weaponStack.add(createEquipSlot(trainee.getWeapon()));

        equipment.add(weaponStack).size(44f, 44f).pad(4f);
        Table microTable = new Table();
        microTable.defaults().size(44f, 44f).pad(4f);
        int col = 0;
        Item[] armors = trainee.getArmor();
        if (armors != null) {
            for (Item armor : armors) {
                Stack armorStack = new Stack();
                armorStack.add(new Image(Main.getAm().getTexture("[Button]NonEquip")));
                armorStack.add(createEquipSlot(armor));
                var cell = microTable.add(armorStack);
                col++;
                if (col >= 2) {
                    col = 0;
                    cell.row();
                }
            }
        }
        equipment.add(microTable);

        // Scroll
        if(itemInvenTable == null) return;
        itemInvenTable.clearChildren();
        int counter = 0;
        for (Item i : ((Player)trainee).getInventory()) {
            counter++;
            Table rowTable = new Table();
            rowTable.center();
            rowTable.setTouchable(Touchable.childrenOnly);

            Button button = new ImageButton( new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[ItemIcon]"+i.getName()))));
            button.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    equip(i);
                }
            });

            rowTable.add(button).size(48f, 48f).pad(4f);

            itemInvenTable.add(rowTable);
            if(counter == 5){
                counter = 0;
                itemInvenTable.row();
            }
        }

        // ================== Training ==================== //
        if(skillTraining == null || trainee.getWeapon() == null) return;
        skillTraining.clearChildren();

        for(Skill s : trainee.getWeapon().getActiveSkill()){
            if(!((Player)trainee).getMoveLearned().containsKey(s.getName())){
                String textureName = "[Icon]" + s.getName();
                Image moveImage = new Image(Main.getAm().getTexture(textureName));
                Label stats = new Label(s.getName(), Main.getAm().getSkin());

                Table infoGroup = new Table();
                infoGroup.setTouchable(Touchable.enabled);
                infoGroup.add(moveImage).size(32,32).padRight(10);
                infoGroup.add(stats).size(64, 32);

                String detailText = String.format("CD: %.2fs\nCastSpeed: %.2fs\nCastHalf: %.2fs\nRecover: %.2fs", s.getCooldown(), s.getSkillCastSpeed(), s.getSkillCastNeed(), s.getSkillRecoverTime());
                String scaleText = (s.getScale() != null && s.getScale().length > 0) ? "--SCALE--\n" + String.join("\n", s.getScale()): "--SCALE--";

                infoGroup.addListener(new ClickListener(){
                    @Override
                    public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                        moveInfo[0].setText(s.getInfo());
                        moveInfo[1].setText(detailText);
                        moveInfo[2].setText(scaleText);
                        for(Label l : moveInfo){
                            l.setVisible(true);
                        }
                    }
                    @Override
                    public void exit(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                        for(Label l : moveInfo){
                            l.setVisible(false);
                        }
                    }
                });




                Button learnedButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Added"))));
                learnedButton.addListener(new ClickListener(){
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        learn(s);
                    }
                });

                skillTraining.add(infoGroup).padRight(75);
                skillTraining.add(learnedButton).row();
            }
        }
    }

    private void learn(Skill skill){
        if(!((Player)trainee).getMoveLearned().containsKey(skill.getName())){
            ((Player)trainee).getMoveLearned().put(skill.getName(), true);
            refresh();
        }
    }

    private Button createEquipSlot(Item item) {
        String texName = (item != null) ? "[ItemIcon]" + item.getName() : "[Button]NonEquip";
        Button btn = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture(texName))));

        if (item != null) {
            btn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    unequip(item);
                }
            });
        }

        return btn;
    }

    private void unequip(Item i){
        if(i == null) return;

        boolean removed = false;

        if (i.getPosition() == Item.Position.WEAPON) {
            if (trainee.getWeapon() == i) {
                trainee.setWeapon(null);
                removed = true;
                if(trainee.containMove("Sweep")){
                    trainee.removeMove("Sweep");
                }
            }
        } else {
            Item[] armors = trainee.getArmor();
            if (armors != null) {
                for (int idx = 0; idx < armors.length; idx++) {
                    if (armors[idx] == i) {
                        armors[idx] = null;
                        removed = true;
                        break;
                    }
                }
            }
        }
        if (removed) {
            ((Player) trainee).getInventory().add(i);
            EntityTexture.reload(trainee);
            refresh();
        }
    }

    private void equip(Item i){
        if(i == null) return;

        if (i.getPosition() == Item.Position.WEAPON) {
            if (trainee.getWeapon() != null) {
                ((Player) trainee).getInventory().add(trainee.getWeapon());
            }

            trainee.setWeapon(i);
            if(!trainee.containMove("Sweep")){
                trainee.addMove("Sweep");
            }
        }
        else{
            int index = switch(i.getPosition()){
                case HEAD -> 0;
                case BODY -> 1;
                case SHOULDER -> 2;
                case ARM -> 3;
                case LEG -> 4;
                case FEET -> 5;
                default -> -1;
            };

            if(index == -1) return;

            Item[] armor = trainee.getArmor();
            if (armor[index] != null) {
                ((Player) trainee).getInventory().add(armor[index]);
            }
            trainee.getArmor()[index] = i;
        }

        ((Player) trainee).getInventory().remove(i);
        EntityTexture.reload(trainee);
        refresh();
    }

    private Table createAdventurePanel(){
        //Table
        Table panel = createSmallTable("AdventureTable");

        //Button
        Table selection = new Table();
        selection.defaults().padTop(5).padBottom(5).size(100,50);

        //Stack Choice
        Stack choices = new Stack();
        choices.setTouchable(Touchable.childrenOnly);
        choices.setSize(100,100);

        Table exploreChoice = createSmallTable("ExploreChoice");

        Button forest = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        forest.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                explore("Forest");
                exploreChoice.setVisible(false);
            }
        });
        Button town = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        town.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                explore("Town");
                exploreChoice.setVisible(false);
            }
        });
        exploreChoice.add(forest).row();
        exploreChoice.add(town).row();

        choices.add(exploreChoice);

        adventureButton[0] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        adventureButton[0].setName("Explore");
        adventureButton[0].addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                exploreChoice.setVisible(!exploreChoice.isVisible());
            }
        });

        //Added to stage
        selection.add(adventureButton[0]).row();
        selection.add(adventureButton[1]).row();
        panel.add(selection);
        panel.add(choices);
        return panel;
    }

    private Table createShopPanel() {
        Table panel = createSmallTable("ShopTable");

        // Create sub screen
        Stack rightScreen = new Stack();
        rightScreen.setTouchable(Touchable.childrenOnly);
        rightScreen.setSize(100,100);
        rightScreen.setVisible(false);

        // --- Create Shop Table
        Table shopTable = new Table();
        shopTable.top().center();
        shopTable.defaults().padBottom(8f).growX();

        Label currentG = new Label("Current Gold: " + ((Player) trainee).getGold(), Main.getAm().getSkin());
        String[] shopItems = Main.json.fromJson(Pattern.ShopPattern.class, Gdx.files.internal("Json/TrainingStuff/Pattern/HarthShopPattern.json")).getName();
        for (String rawItem : shopItems) {
            String[] splitting = rawItem.split("#");
            if (splitting.length < 3) continue;

            String itemName = splitting[0];
            String textureKey = splitting[1];
            int price = Integer.parseInt(splitting[2]);

            Table rowTable = new Table();
            rowTable.setTouchable(Touchable.childrenOnly);

            String textureName = "[ItemIcon]" + textureKey;
            if(!Main.getAm().textureContain(textureName)){
                textureName = "[ItemIcon]Iron Boots";
            }
            ImageButton itemBtn = new ImageButton( new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture(textureName))));
            itemBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    bought(itemName, textureKey, price, currentG);
                }
            });

            Label infoLabel = new Label(textureKey + "\n" + price + "G", Main.getAm().getSkin());
            infoLabel.setWrap(true);

            rowTable.add(itemBtn).size(48f, 48f).padRight(8f);
            rowTable.add(infoLabel).width(100).expandX().left();

            shopTable.add(rowTable).row();
        }

        ScrollPane scrollPane = new ScrollPane(shopTable, Main.getAm().getSkin());
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setOverscroll(false, false);

        rightScreen.add(scrollPane);

        Button itemButton = new ImageButton(new TextureRegionDrawable( new TextureRegion(Main.getAm().getTexture("[Button]Confirm"))));
        itemButton.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                rightScreen.setVisible(!rightScreen.isVisible());
            }
        });

        panel.add(itemButton).size(80f, 40f).top().padRight(12f);
        panel.add(rightScreen).size(190f, 280f).expandY().top().row();
        panel.add(currentG);

        return panel;
    }

    private void bought(String type, String name, int price, Label currentG){
        if(((Player)trainee).getGold() >= price){
            ((Player)trainee).setGold(((Player)trainee).getGold() - price);
            if (name != null) {
                name = name.replace(" ", "");
            }

            boolean isWeapon = type.contentEquals("Heavy") || type.contentEquals("Light") || type.contentEquals("Medium") || type.contentEquals("Super Light");

            String root = isWeapon ? "Weapon" : "Armor";

            if(type.contentEquals("SkillBook")){
                root = "TrainingStuff/";
            }

            ((Player)trainee).getInventory().add(Main.json.fromJson(Item.class, Gdx.files.internal("Json/" + root + "/" + type + "/" + name + ".json")));
            currentG.setText("Current Gold: " + ((Player) trainee).getGold());
            refresh();
            addTrainingStuff();
        }
    }

    // ============================================================ TRAINING ==============================================================

    private void createLesson(int lessonIndex, int stuffIndex){
        lesson[lessonIndex] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Added"))));
        lesson[lessonIndex].addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                gainStats(stuffs[stuffIndex]);
                textureIndex = 0;
            }
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if(pointer == -1) statsLabelChange(stuffs[stuffIndex], true);
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if(pointer == -1) statsLabelChange(stuffs[stuffIndex], false);
            }
        });
    }
    private void createTrainingStuff() {
        String[] stfStr = Main.json.fromJson(Pattern.TrainingStuff.class, Gdx.files.internal("Json/TrainingStuff/Pattern/HarthPattern.json")).getStuffs();
        stuffs = Pattern.TrainingStuff.getStuff(stfStr);

        for(int i = 0; i < 5; i++){
            if(stuffs[i] == null) continue;
            switch(stuffs[i].getName()){
                case "CON": createLesson(0, i); break;
                case "DEX": createLesson(1, i); break;
                case "STR": createLesson(2, i); break;
                case "INT": createLesson(3, i); break;
                case "WIS": createLesson(4, i); break;
            }
        }
    }

    private void addTrainingStuff(){
        if(((Player)trainee).hasItem("Spell Book For Beginner") && lesson[3] == null){
            int index = 0;
            for(int i = 0; i < 5; i++){
                if(stuffs[i] == null) {
                    index = i;
                    break;
                }
            }

            com.klapt.model.TrainingStuff train = new TrainingStuff();
            train.setName("INT");
            train.setAmount(1);
            train.setLevel(1);
            train.setDecrease(4);
            stuffs[index] = train;

            createLesson(3,index);
            Table tempLabelTable = trainingTable.findActor("TempLabelTable");
            tempLabelTable.clearChildren();
            for(int i = 0; i < 5; i++){
                statsString[i] = switch(i){
                    case 0 -> "CON: " + trainee.getCon();
                    case 1 -> "DEX: " + trainee.getDex();
                    case 2 -> "STR: " + trainee.getStr();
                    case 3 -> "INT: " + trainee.getIntel();
                    case 4 -> "WIS: " + trainee.getWis();
                    default ->  "";
                };

                statsLabel[i] = new Label(statsString[i], Main.getAm().getSkin());
                tempLabelTable.add(statsLabel[i]);

                if(lesson[i] != null) tempLabelTable.add(lesson[i]).size(50, statsLabel[i].getHeight()).padLeft(10).row();
                else {
                    tempLabelTable.add().height(statsLabel[i].getHeight()).row();
                }
            }
        }
    }
    private Table createTrainingPanel() {
        Table panel = createSmallTable("TrainingTable");

        //Table settings
        Stack stacked = EntityRenderer.getAllTexture(trainee);
        stacked.setName("Entity");
        panel.add(stacked).size(GameScreen.imageTile * 2,GameScreen.imageTile * 2).padLeft(-30);

        Table tempLabelTable = new Table();
        tempLabelTable.setName("TempLabelTable");
        tempLabelTable.defaults().align(Align.left).width(50).height(20).padBottom(5).padTop(5);

        for(int i = 0; i < 5; i++){
            statsString[i] = switch(i){
                case 0 -> "CON: " + trainee.getCon();
                case 1 -> "DEX: " + trainee.getDex();
                case 2 -> "STR: " + trainee.getStr();
                case 3 -> "INT: " + trainee.getIntel();
                case 4 -> "WIS: " + trainee.getWis();
                default ->  "";
            };

            statsLabel[i] = new Label(statsString[i], Main.getAm().getSkin());
            tempLabelTable.add(statsLabel[i]);

            if(lesson[i] != null) tempLabelTable.add(lesson[i]).size(50, statsLabel[i].getHeight()).padLeft(10).row();
            else {
                tempLabelTable.add().height(statsLabel[i].getHeight()).row();
            }
        }

        tempLabelTable.setSize(150,150);
        panel.add(tempLabelTable).padLeft(20).top().row();

        skillTraining = createSmallTable("SkillTraining");
        skillTraining.setVisible(true);
        skillTraining.defaults().align(Align.left).size(32,32);

        refresh();

        ScrollPane scrollPane = new ScrollPane(skillTraining, Main.getAm().getSkin());
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setOverscroll(false, false);

        panel.add(scrollPane).expandX().size(300,128).colspan(2).row();


        for(int i = 0; i < moveInfo.length;i ++){
            moveInfo[i] = new Label("", Main.getAm().getSkin());
            moveInfo[i].setWrap(true);
            moveInfo[i].setVisible(false);
        }
        panel.add(moveInfo[0]).size(300,64).colspan(2).top().right().align(Align.left).row();
        panel.add(moveInfo[1]).width(150).align(Align.topLeft);
        panel.add(moveInfo[2]).width(150).align(Align.left).top();

        return panel;
    }

    //==================================== ACTION TABLE ===============================================

    private Table createActionTable(){
        Table panel = new Table();
        panel.setName("ActionTable");
        panel.setTouchable(Touchable.childrenOnly);
        panel.defaults().pad(5f).padLeft(20f).padRight(20).size(100,50);

        actionButton[0] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Train"))));
        actionButton[0].setName("TrainButton");

        actionButton[0].addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                textureIndex = 1;
                turnDown(0);
            }
        });

        actionButton[1] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Adventure"))));
        actionButton[1].setName("ExploreButton");
        actionButton[1].addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                textureIndex = 1;
                turnDown(1);
            }
        });
        actionButton[2] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Shop"))));
        actionButton[2].setName("ShopButton");
        actionButton[2].addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                textureIndex = 1;
                turnDown(2);
            }
        });

        actionButton[3] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Inventory"))));
        actionButton[3].setName("InventoryButton");
        actionButton[3].addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                textureIndex = 1;
                turnDown(3);
            }
        });


        panel.padBottom(20);
        panel.add(actionButton[0]);
        panel.add(actionButton[1]).row();
        panel.add(actionButton[2]);
        panel.add(actionButton[3]);

        return panel;
    }

    private void gainStats(TrainingStuff stuff){
        if(stuff == null) return;

        System.out.printf("%d %d %d %d %d\n", trainee.getCon(), trainee.getDex(), trainee.getWis(), trainee.getStr(), trainee.getIntel());

        switch(stuff.getName()){
            case "CON":
                trainee.setCon(trainee.getCon() + stuff.getAmount());
                statsString[0] = "CON: " + trainee.getCon();
                statsLabel[0].setText(statsString[0]);
                break;
            case "DEX":
                trainee.setDex(trainee.getDex() + stuff.getAmount());
                statsString[1] = "DEX: " + trainee.getDex();
                statsLabel[1].setText(statsString[1]);
                break;
            case "INT":
                trainee.setIntel(trainee.getIntel() + stuff.getAmount());
                statsString[3] = "INT: " + trainee.getIntel();
                statsLabel[3].setText(statsString[3]);
                break;
            case "WIS":
                trainee.setWis(trainee.getWis() + stuff.getAmount());
                statsString[4] = "WIS: " + trainee.getWis();
                statsLabel[4].setText(statsString[4]);
                break;
            case "STR":
                trainee.setStr(trainee.getStr() + stuff.getAmount());
                statsString[2] = "STR: " + trainee.getStr();
                statsLabel[2].setText(statsString[2]);
                break;
        }
        System.out.printf("%d %d %d %d %d\n", trainee.getCon(), trainee.getDex(), trainee.getWis(), trainee.getStr(), trainee.getIntel());
        updateProcess(stuff.getDecrease());
        trainingTable.setVisible(false);
    }

    private void updateProcess(int amount){
        process -= amount;
        processLabel.setText("Process: " +  process);
    }

    private void turnDown(int type){
        switch(type){
            case 0:
                if(trainingTable == null) break;
                if(!trainingTable.isVisible()){
                    trainingTable.setVisible(true);

                    adventureTable.setVisible(false);
                    inventoryTable.setVisible(false);
                    shopTable.setVisible(false);
                }else{
                    trainingTable.setVisible(false);
                    textureIndex = 0;
                }
                break;
            case 1:
                if(adventureTable == null) break;
                if(!adventureTable.isVisible()){
                    adventureTable.setVisible(true);

                    trainingTable.setVisible(false);
                    shopTable.setVisible(false);
                    inventoryTable.setVisible(false);
                }else{
                    adventureTable.setVisible(false);
                    textureIndex = 0;
                }
                break;
            case 2:
                if(shopTable == null) break;
                if(!shopTable.isVisible()){
                    shopTable.setVisible(true);

                    trainingTable.setVisible(false);
                    adventureTable.setVisible(false);
                    inventoryTable.setVisible(false);
                }else{
                    shopTable.setVisible(false);
                    textureIndex = 0;
                }
                break;
            case 3:
                if(inventoryTable == null) break;
                if(!inventoryTable.isVisible()){
                    inventoryTable.setVisible(true);

                    trainingTable.setVisible(false);
                    adventureTable.setVisible(false);
                    shopTable.setVisible(false);
                }else{
                    inventoryTable.setVisible(false);
                    textureIndex = 0;
                }
                break;
        }
    }

    private void explore(String type){
        Entity enemy = null;
        switch (type){
            case "Forest":
                enemy = EntityFactory.generate("Json/Entity/Pattern/Monster/Harth.json");
                break;
            case "Town":
                break;
        }
        MoveManager.onCDSkill(trainee, 100);
        EntityBehavior.statusProcessing(trainee, 100);
        trainee.resetActionTime();

        gh.startCombat(enemy);

        adventureTable.setVisible(false);
        textureIndex = 0;
        visible = false;
    }

    private void statsLabelChange(TrainingStuff stuff, boolean isAdded) {
        if(stuff == null) return;
        int idx = switch (stuff.getName()) {
            case "CON" -> 0;
            case "DEX" -> 1;
            case "STR" -> 2;
            case "INT" -> 3;
            case "WIS" -> 4;
            default -> -1;
        };
        if (idx == -1) return;

        statsLabel[idx].setText(isAdded ? statsString[idx] + "^" : statsString[idx]);
    }

    public void draw(float width, float height) {
        if(visible) Main.getBatch().draw(bgTexture[textureIndex], 0, 0, width, height);
    }
}
