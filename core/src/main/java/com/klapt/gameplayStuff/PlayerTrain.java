package com.klapt.gameplayStuff;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.*;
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

import java.util.Arrays;
import java.util.HashMap;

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
    Texture[] bgTexture = new Texture[5];
    int textureIndex = 0;

    Table skillTraining;
    Label[] moveInfo = new Label[3];

    //Inventory
    Table itemInvenTable, equipment;
    Group characterGroup;

    //Shop
    Table sell, sellPanel, shopInventory, currentPanel = new Table();
    HashMap<String, Integer> allItemPrice;
    HashMap<String, Integer> itemChosen = new HashMap<>();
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
        bgTexture[2] = Main.getAm().getTexture("[UI]TrainingBackground");
        bgTexture[3] = Main.getAm().getTexture("[UI]InventoryBackground");
        bgTexture[4] = Main.getAm().getTexture("[UI]ShopBackground");

        allItemPrice = Main.json.fromJson(Pattern.ItemPrice.class, Gdx.files.internal("Json/TrainingStuff/Pattern/ShopSellPrice.json")).getPrice();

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
        characterGroup = EntityRenderer.getAllTexture(trainee,GameScreen.imageTile * 2,GameScreen.imageTile * 2);
        panel.add(characterGroup).size(GameScreen.imageTile * 2,GameScreen.imageTile * 2).padLeft(-25);
        equipment = new Table();
        panel.add(equipment).row();

        itemInvenTable = new Table();
        itemInvenTable.top().left();
        itemInvenTable.defaults().padBottom(8f).left();

        refresh();

        ScrollPane scrollPane = createScrollPane(itemInvenTable, "itemInventory");
        scrollPane.setVisible(true);

        panel.add(scrollPane).size(300,200).expandX().expandY().colspan(2);

        return panel;
    }

    private void refresh() {
        // ============= Inventory ============ //
        // Stack
        characterGroup.clearChildren();
        characterGroup.addActor(EntityRenderer.getAllTexture(trainee, GameScreen.imageTile * 2, GameScreen.imageTile * 2));
        if (trainingTable != null) {
            Group gr = trainingTable.findActor("Entity");
            gr.clearChildren();
            gr.addActor(EntityRenderer.getAllTexture(trainee, GameScreen.imageTile * 2, GameScreen.imageTile * 2));
        }
        // Equipment
        equipment.clearChildren();

        Stack weaponStack = new Stack();
        weaponStack.add(new Image(Main.getAm().getTexture("[Button]NonEquip")));
        weaponStack.add(createEquipSlot(trainee.getWeapon()));


        // Inside
        Table equipA = new Table();
        equipA.defaults().size(32, 32).pad(4f);

        Table microTableA = new Table();
        microTableA.defaults().size(32, 32).pad(4f);

        Item[] inside = trainee.getInsideArmor();
        if (inside != null) {
            for (int i = 0; i < inside.length; i++) {
                Item armor = inside[i];
                Stack armorStack = new Stack();

                armorStack.add(new Image(Main.getAm().getTexture("[Button]NonEquip")));
                armorStack.add(createEquipSlot(armor));

                Item.Position pos = null;
                if (armor != null) pos = armor.getPosition();
                else {
                    if (i == 2) pos = Item.Position.SHOULDER;
                    if (i == 3) pos = Item.Position.ARM;
                }

                if (pos == Item.Position.SHOULDER || pos == Item.Position.ARM) {
                    equipA.add(armorStack).row();
                } else {
                    microTableA.add(armorStack).row();
                }
            }
        }
        equipA.add().size(32, 32).pad(4f);


        //Armor
        Table equip = new Table();
        equip.defaults().size(32, 32).pad(4f);

        Table microTable = new Table();
        microTable.defaults().size(32, 32).pad(4f);

        Item[] armors = trainee.getArmor();
        if (armors != null) {
            for (int i = 0; i < armors.length; i++) {
                Item armor = armors[i];
                Stack armorStack = new Stack();

                armorStack.add(new Image(Main.getAm().getTexture("[Button]NonEquip")));
                armorStack.add(createEquipSlot(armor));

                Item.Position pos = null;
                if (armor != null) pos = armor.getPosition();
                else {
                    if (i == 2) pos = Item.Position.SHOULDER;
                    if (i == 3) pos = Item.Position.ARM;
                }

                if (pos == Item.Position.SHOULDER || pos == Item.Position.ARM) {
                    equip.add(armorStack).row();
                } else {
                    microTable.add(armorStack).row();
                }
            }
        }
        equip.add(weaponStack).size(32, 32).pad(4f);

        equipment.add(equipA);
        equipment.add(microTableA).padRight(5f);
        equipment.add(equip);
        equipment.add(microTable);

        // Scroll
        if (itemInvenTable != null) {
            itemInvenTable.clearChildren();
            int counter = 0;
            for (Item i : ((Player) trainee).getInventory()) {
                counter++;
                Table rowTable = new Table();
                rowTable.center();
                rowTable.setTouchable(Touchable.childrenOnly);

                Button button = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[ItemIcon]" + i.getName()))));
                button.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        equip(i);
                    }
                });

                rowTable.add(button).size(48f, 48f).pad(4f);

                itemInvenTable.add(rowTable);
                if (counter == 5) {
                    counter = 0;
                    itemInvenTable.row();
                }
            }
        }
        // ================== Training ==================== //
        if (skillTraining != null){
            skillTraining.clearChildren();

            createBookBar();
            ScrollPane sp = null;

            if (trainingTable != null) {
                sp = trainingTable.findActor("SkillLearnScrollPane");
            }

            if(trainee.getWeapon() == null) {
                if(sp != null) {
                    sp.setVisible(false);
                    if(!((Player)trainee).getLessonLearned().containsKey("Basic Magic Knowledge Book") && ((Player)trainee).hasItem("Basic Magic Knowledge Book")) sp.setVisible(true);
                }
            }else{
                boolean isAdded = false;
                for(Skill s : trainee.getWeapon().getActiveSkill()){
                    if(!((Player)trainee).getMoveLearned().containsKey(s.getName())){
                        String textureName = "[Icon]" + s.getName();
                        Image moveImage = new Image(Main.getAm().getTexture(textureName));
                        Label stats = new Label(s.getName(), Main.getAm().getSkin());

                        Table infoGroup = new Table();
                        infoGroup.setTouchable(Touchable.enabled);
                        infoGroup.add(moveImage).size(32,32).padRight(10);
                        infoGroup.left();
                        infoGroup.add(stats).width(190).height(32).left();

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

                        skillTraining.add(infoGroup).size(232,32).padRight(16);
                        skillTraining.add(learnedButton).size(32,32).row();

                        if(!isAdded) isAdded = true;
                    }
                }
                if(sp != null) sp.setVisible(isAdded);
            }
        }

        // =================== SHOP ======================== //
        if(sell != null){
            sell.clearChildren();
            for (String name : itemChosen.keySet()) {
                // Create a row
                Table rowTable = new Table();
                rowTable.center();
                rowTable.setTouchable(Touchable.childrenOnly);
                rowTable.defaults().size(32,32);

                //Create an icon
                String textureName = name.split("#")[0];
                Image button = new Image(Main.getAm().getTexture("[ItemIcon]" + textureName));
                button.addListener(new ClickListener(){
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        itemChosen.remove(name);
                        refresh();
                    }
                });

                rowTable.add(button).size(32, 32).pad(4f).padRight(30f);

                //Create
                Label currentPrice = new Label(Integer.toString(itemChosen.get(name)), Main.getAm().getSkin());
                currentPrice.setAlignment(Align.center);

                rowTable.add(currentPrice).width(32).center();

                //Apply to sell table
                sell.add(rowTable);
                sell.row();
            }
            refreshInventory();
        }
    }
    private void refreshInventory(){
        shopInventory.clearChildren();
        int counter = 0, coordinate = 0;

        for (Item i : ((Player) trainee).getInventory()) {
            counter++;
            Table rowTable = new Table();
            rowTable.center();
            rowTable.setTouchable(Touchable.childrenOnly);

            String name = "[ItemIcon]" + i.getName();
            Button button = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture(name))));
            int finalCoordinate = coordinate;
            button.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if(itemChosen.containsKey(i.getName() + "#" + finalCoordinate)) return;

                    int price = allItemPrice.get(i.getName());

                    int buffer = 0;
                    switch(currentPanel.getName()){
                        case "Mart":
                            if(i.hasSpecial(Item.Special.CRAP)){
                                buffer = 2;
                            }
                            break;
                        case "Blacksmith":
                            if(i.hasSpecial(Item.Special.PROTECT)){
                                buffer = 5;
                            }else if(i.hasSpecial(Item.Special.ATTACK)){
                                buffer = 2;
                            }
                            break;
                        case "MagicShop":
                            if(i.hasSpecial(Item.Special.MAGIC)){
                                buffer = 4;
                            }
                            break;
                    }
                    price += buffer;

                    itemChosen.put(i.getName() + "#" + finalCoordinate, price);
                    refresh();
                }
            });

            rowTable.add(button).size(48f, 48f).pad(4f);

            shopInventory.add(rowTable);
            if (counter == 5) {
                counter = 0;
                shopInventory.row();
            }
            coordinate++;
        }
        refreshTotalGold();
    }

    private void refreshTotalGold(){
        if(shopTable != null){
            long total = 0;
            for(int price : itemChosen.values()){
                total += price;
            }
            Actor a = shopTable.findActor("TotalGold");
            ((Label)a).setText("Total: " + total);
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

    private boolean removeFrom(Item[] arr, Item i) {
        if (arr == null) return false;
        for (int idx = 0; idx < arr.length; idx++) {
            if (arr[idx] == i) {
                arr[idx] = null;
                return true;
            }
        }
        return false;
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
            boolean isInsideArmor = Arrays.asList(i.getSpecial()).contains(Item.Special.SECOND);
            Item[] armors = isInsideArmor ? trainee.getInsideArmor() : trainee.getArmor();
            if (armors != null) {
                removed = removeFrom(trainee.getInsideArmor(), i) || removeFrom(trainee.getArmor(), i);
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

        Item[] insideArmor = trainee.getInsideArmor();
        Item[] outsideArmor = trainee.getArmor();

        if (i.getPosition() == Item.Position.WEAPON) { // Weapon
            if (trainee.getWeapon() != null) {
                ((Player) trainee).getInventory().add(trainee.getWeapon());
            }

            trainee.setWeapon(i);
            if(!trainee.containMove("Sweep")){
                trainee.addMove("Sweep");
            }
        }
        else{                                          // Armor
            //Get Armor Index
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
            //Check if inside or outside
            boolean isInsideArmor = i.hasSpecial(Item.Special.SECOND);

            //If there's a item in that index
            if(isInsideArmor){
                if(outsideArmor[index] != null && insideArmor[index] != null){
                    //Take that item out
                    ((Player)trainee).getInventory().add(insideArmor[index]);
                }
            }else{
                if(outsideArmor[index] != null) ((Player)trainee).getInventory().add(outsideArmor[index]);
            }

            //Equip
            if(isInsideArmor){
                if(outsideArmor[index] == null){
                    outsideArmor[index] = i;
                }else{
                    insideArmor[index] = i;
                }
            }
            else outsideArmor[index] = i;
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

    private Button createShopButton(Table table, ScrollPane pane,String textureName){
        Button button = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture(textureName))));
        button.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                table.setVisible(!table.isVisible());
                if(table.isVisible() && pane.isVisible()) pane.setVisible(false);
                currentPanel = table;
            }
        });

        return button;
    }

    private Button createShopButton(Table table, Table pane,String textureName){
        Button button = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture(textureName))));
        button.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                table.setVisible(!table.isVisible());
                if(table.isVisible() && pane.isVisible()) pane.setVisible(false);
                currentPanel = table;
                Stack tab = shopTable.findActor("RightScreenOfShopPanel");
                for(Actor a : tab.getChildren()){
                    if(a != table) a.setVisible(false);
                }
            }
        });

        return button;
    }

    private void createMartBuy(Table buy, Table option, ScrollPane scrollPane){
        buy.top();
        buy.setVisible(false);

        createMartOption(buy, sellPanel, option);

        Button back = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Back"))));
        back.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                buy.setVisible(!buy.isVisible());
                option.setVisible(!option.isVisible());
            }
        });

        buy.add(back).size(80f, 40f).pad(-10,30,10,-10).right().row();
        buy.add(scrollPane).height(160).padLeft(10);
    }

    private Table createShopPanel() {
        Table panel = createSmallTable("ShopTable");

        // Create sub screen
        Stack rightScreen = new Stack();
        rightScreen.setName("RightScreenOfShopPanel");
        rightScreen.setTouchable(Touchable.childrenOnly);
        rightScreen.setSize(100,100);
        rightScreen.setVisible(true);

        // --- Create Shop Table
        Label currentG = new Label("Current Gold: " + ((Player) trainee).getGold(), Main.getAm().getSkin());
        currentG.setName("Gold");
        Table martTable = createMarketTable(currentG, "Json/TrainingStuff/Pattern/HarthShopPattern.json");
        Table blacksmithTable = createMarketTable(currentG, "Json/TrainingStuff/Pattern/HarthBlacksmithPattern.json");
        Table magicShopTable = createMarketTable(currentG, "Json/TrainingStuff/Pattern/HarthMagicShopPattern.json");

        ScrollPane scrollPaneM = createScrollPane(martTable, "Mart");
        scrollPaneM.setVisible(true);

        ScrollPane scrollPaneB = createScrollPane(blacksmithTable, "Blacksmith");
        scrollPaneB.setVisible(true);

        ScrollPane scrollPaneMS = createScrollPane(magicShopTable, "MagicShop");
        scrollPaneMS.setVisible(true);

        // --- Create mart option (Buy or Sell)
        sellPanel = createMartSell();

        //Mart
        Table martBuy = new Table();
        Table martOption = new Table();
        martOption.setName("Mart");
        createMartBuy(martBuy, martOption, scrollPaneM);

        //Blacksmith
        Table blacksmithBuy = new Table();
        Table blacksmithOption = new Table();
        blacksmithOption.setName("Blacksmith");
        createMartBuy(blacksmithBuy, blacksmithOption, scrollPaneB);

        //Magic shop
        Table magicShopBuy = new Table();
        Table magicShopOption = new Table();
        magicShopOption.setName("MagicShop");
        createMartBuy(magicShopBuy, magicShopOption, scrollPaneMS);

        rightScreen.add(sellPanel);

        rightScreen.add(martOption);
        rightScreen.add(martBuy);

        rightScreen.add(blacksmithOption);
        rightScreen.add(blacksmithBuy);

        rightScreen.add(magicShopOption);
        rightScreen.add(magicShopBuy);


        // --- Create Button
        Table itemButton = new Table();
        itemButton.defaults().padTop(10f).size(80f, 40f);
        itemButton.setName("ShopButtonName");

        Button itemButtonM = createShopButton(martOption, martBuy,"[Button]Mart");
        Button itemButtonB = createShopButton(blacksmithOption, blacksmithBuy,"[Button]Blacksmith");
        Button itemButtonMS = createShopButton(magicShopOption, magicShopBuy,"[Button]MagicShop");

        itemButton.add(itemButtonM).row();
        itemButton.add(itemButtonB).row();
        itemButton.add(itemButtonMS).row();

        panel.add(itemButton).width(80f).top().padRight(12f);
        panel.add(rightScreen).size(190f, 280f).expandY().top().row();
        panel.add(currentG).width(100).padLeft(-20);

        return panel;
    }

    private Table createMartSell(){
        Table panel = createSmallTable("MartSell");
        panel.setVisible(false);
        panel.pad(0);
        panel.defaults().padTop(10).padLeft(10);

        Button back = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Back"))));
        back.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                panel.setVisible(!panel.isVisible());
                currentPanel.setVisible(!currentPanel.isVisible());
                itemChosen.clear();
                refresh();
            }
        });

        panel.add(back).size(80f, 40f).pad(-10, 10, 10, 0).right().colspan(2).row();

        // Create sell table
        sell = new Table();
        sell.center().top();
        shopInventory = new Table();
        shopInventory.top().left();
        shopInventory.defaults().left().top();
        refresh();

        Button confirm = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]ConfirmSell"))));
        confirm.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // Gold gain
                int total = 0;
                for(int price : itemChosen.values()){
                    total += price;
                }

                ((Player)trainee).setGold(((Player)trainee).getGold() + total);
                Actor label = shopTable.findActor("Gold");
                if(label != null) ((Label)label).setText("Current Gold: " + ((Player) trainee).getGold());

                // Remove item from inventory
                java.util.List<Item> inventory = ((Player)trainee).getInventory();
                for(int i = inventory.size() - 1; i >= 0; i--){
                    Item item = inventory.get(i);
                    String name = item.getName() + "#" + i;
                    if(itemChosen.containsKey(name)){
                        inventory.remove(i);
                        itemChosen.remove(name);
                    }
                }

                itemChosen.clear();
                refresh();
            }
        });
        ScrollPane selling = createScrollPane(sell, "Selling");
        selling.setVisible(true);

        ScrollPane inv = createScrollPane(shopInventory, "Selling");
        inv.setVisible(true);

        panel.add(selling).size(170,150).colspan(2).row();

        Label label = new Label("Total: 0", Main.getAm().getSkin());
        label.setName("TotalGold");
        label.setWrap(true);

        panel.add(label).size(80f, 40f).left().padRight(5);
        panel.add(confirm).size(80f, 40f).right().row();

        panel.add(inv).size(170,125).right().colspan(2).row();

        return panel;
    }

    private void createMartOption(Table buyMart, Table sellMart, Table option){
        option.center().top();
        option.defaults().padTop(15f);
        option.setVisible(false);

        Button buy = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Buy"))));
        buy.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                buyMart.setVisible(!buyMart.isVisible());
                option.setVisible(!buyMart.isVisible());
                itemChosen.clear();
                refresh();
            }
        });

        Button sell = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Sell"))));
        sell.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                sellMart.setVisible(!sellMart.isVisible());
                option.setVisible(!sellMart.isVisible());
                itemChosen.clear();
                refresh();
            }
        });

        option.add(buy).padTop(45).row();
        option.add(sell).row();
    }

    private Table createMarketTable(Label currentG, String filePath){
        Table shopTable = new Table();
        shopTable.center().top();
        shopTable.defaults().top().padBottom(8f).growX();

        String[] shopItems = Main.json.fromJson(Pattern.ShopPattern.class, Gdx.files.internal(filePath)).getName();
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
        return shopTable;
    }

    private ScrollPane createScrollPane(Table table, String name){
        ScrollPane scrollPane = new ScrollPane(table, Main.getAm().getScrollPaneStyle());
        scrollPane.setName(name + "ScrollPane");
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setOverscroll(false, false);
        scrollPane.setVisible(false);
        return scrollPane;
    }

    private void bought(String type, String name, int price, Label currentG){
        if(((Player)trainee).getGold() >= price){
            ((Player)trainee).setGold(((Player)trainee).getGold() - price);
            if (name != null) {
                name = name.replace(" ", "");
            }

            boolean isWeapon = type.contentEquals("Heavy") || type.contentEquals("Light") || type.contentEquals("Medium") || type.contentEquals("Super Light");

            String root = isWeapon ? "Weapon" : "Armor";

            if(type.contentEquals("Book")){
                root = "TrainingStuff/";
            }

            ((Player)trainee).getInventory().add(Main.json.fromJson(Item.class, Gdx.files.internal("Json/" + root + "/" + type + "/" + name + ".json")));
            currentG.setText("Current Gold: " + ((Player) trainee).getGold());
            refresh();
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
        if(((Player)trainee).getLessonLearned().containsKey("Basic Magic Knowledge Book") && lesson[3] == null){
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

    private void createBookBar(){
        if(!((Player)trainee).getLessonLearned().containsKey("Basic Magic Knowledge Book") && ((Player)trainee).hasItem("Basic Magic Knowledge Book") && skillTraining.findActor("Basic Magic Knowledge Book") == null){
            createBookLearned("Basic Magic Knowledge Book");
        }
    }

    private void createBookLearned(String str){
        String textureName = "[ItemIcon]" + str;
        Image moveImage = new Image(Main.getAm().getTexture(textureName));
        Label stats = new Label(str, Main.getAm().getSkin());

        Table infoGroup = new Table();
        infoGroup.setName("str");
        infoGroup.setTouchable(Touchable.enabled);
        infoGroup.add(moveImage).size(32,32).padRight(10);
        infoGroup.left();
        infoGroup.add(stats).width(190).height(32).left();
        String name = str;
        if (name != null) {
            name = name.replace(" ", "");
        }
        Item borrow = Main.json.fromJson(Item.class, Gdx.files.internal("Json/TrainingStuff/Book/" + name + ".json"));
        String detail = borrow.getIntScale();

        infoGroup.addListener(new ClickListener(){
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                moveInfo[0].setText(detail);
                moveInfo[0].setVisible(true);
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                moveInfo[0].setVisible(false);
            }
        });

        Button learn = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Added"))));
        learn.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                ((Player)trainee).getLessonLearned().put(str, true);
                addTrainingStuff();
                refresh();
                infoGroup.remove();
                learn.remove();
                updateProcess(borrow.getRequiredInt());
            }
        });

        skillTraining.add(infoGroup).size(232,32).padRight(16);
        skillTraining.add(learn).size(32,32).row();
    }
    private Table createTrainingPanel() {
        Table panel = createSmallTable("TrainingTable");

        //Table settings
        Group gr = EntityRenderer.getAllTexture(trainee,GameScreen.imageTile * 2,GameScreen.imageTile * 2);
        gr.setName("Entity");
        panel.add(gr).size(GameScreen.imageTile * 2,GameScreen.imageTile * 2).padLeft(-30);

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
        skillTraining.defaults().align(Align.left).size(32,32).padBottom(10);

        refresh();
        skillTraining.pad(10,10,10,10);
        skillTraining.align(Align.topLeft);
        ScrollPane scrollPane = createScrollPane(skillTraining, "SkillLearn");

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
                textureIndex = 2;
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
                textureIndex = 4;
                turnDown(2);
            }
        });

        actionButton[3] = new ImageButton(new TextureRegionDrawable(new TextureRegion(Main.getAm().getTexture("[Button]Inventory"))));
        actionButton[3].setName("InventoryButton");
        actionButton[3].addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                textureIndex = 3;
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
    }

    private void updateProcess(int amount){
        process -= amount;
        processLabel.setText("Process: " +  process);
        trainingTable.setVisible(false);
        adventureTable.setVisible(false);
        shopTable.setVisible(false);
        inventoryTable.setVisible(false);
        textureIndex = 0;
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
