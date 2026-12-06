package com.klapt.utilityTool;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import lombok.Getter;

import java.util.HashMap;

public class AssetManager {
    HashMap<String, Texture> textures = new HashMap<>();
    @Getter
    Skin skin = new Skin(Gdx.files.internal("uiskin.json"));
    @Getter
    ScrollPane.ScrollPaneStyle scrollPaneStyle;

    String VIETNAMESE_CHARS = FreeTypeFontGenerator.DEFAULT_CHARS
        + "“”‘’—–…•«»°×÷©™"
        + "aáàảãạăắằẳẵặâấầẩẫậeéèẻẽẹêếềểễệiíìỉĩịoóòỏõọôốồổỗộơớờởỡợuúùủũụưứừửữựyýỳỷỹỵđ"
        + "AÁÀẢÃẠĂẮẰẲẴẶÂẤẦẨẪẬEÉÈẺẼẸÊẾỀỂỄỆIÍÌỈĨỊOÓÒỎÕỌÔỐỒỔỖỘƠỚỜỞỠỢUÚÙỦŨỤƯỨỪỬỮỰYÝỲỶỸỴĐ";
    FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("Font/VT323-Regular.ttf"));
    FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();

    private AssetManager(){
        getAllTexture();

        loadFont();
        loadScrollStyle();
    }

    private void loadScrollStyle(){
        scrollPaneStyle = new ScrollPane.ScrollPaneStyle();
        scrollPaneStyle.vScrollKnob = new TextureRegionDrawable(new TextureRegion(getTexture("[Button]ScrollKnob")));
        scrollPaneStyle.vScrollKnob.setMinWidth(12);
        scrollPaneStyle.vScroll = new TextureRegionDrawable(new TextureRegion(getTexture("[Button]Scroll")));
    }

    private void loadFont() {
        parameter.size = 40;
        parameter.characters = VIETNAMESE_CHARS;
        parameter.minFilter = Texture.TextureFilter.Linear;
        parameter.magFilter = Texture.TextureFilter.Linear;

        BitmapFont vnFont = generator.generateFont(parameter);
        vnFont.getData().setScale(0.45f);
        vnFont.setUseIntegerPositions(false);
        generator.dispose();
        skin.get(Label.LabelStyle.class).font = vnFont;
    }

    private void getAllTexture() {
        textures.put("Temper", new Texture(Gdx.files.internal("Entity/temper.png")));
        textures.put("Human", new Texture(Gdx.files.internal("Entity/human.png")));
        textures.put("Elf", new Texture(Gdx.files.internal("Entity/elf.png")));
        textures.put("Dwarf", new Texture(Gdx.files.internal("Entity/dwarf.png")));
        textures.put("BGTemper", new Texture(Gdx.files.internal("Background/psor.png")));
        textures.put("Bone", new Texture(Gdx.files.internal("Entity/bone.png")));

        textures.put("[BG]Edgarth", new Texture(Gdx.files.internal("Background/Edgarth.png")));
        textures.put("[UI]Training", new Texture(Gdx.files.internal("Background/TrainImage.png")));

        textures.put("[UI]TrainingBackground", new Texture(Gdx.files.internal("Background/trainingUIBackground.png")));
        textures.put("[UI]InventoryBackground", new Texture(Gdx.files.internal("Background/inventoryUIBackground.png")));
        textures.put("[UI]ShopBackground", new Texture(Gdx.files.internal("Background/shopUIBackground.png")));
//Item
        textures.put("[Item]Straight Sword", new Texture(Gdx.files.internal("Image/Weapon/Medium/straightSword.png")));
        textures.put("[Item]Wooden Staff", new Texture(Gdx.files.internal("Image/Weapon/Super Light/woodenStaff.png")));
        textures.put("[Item]Chef's Knife", new Texture(Gdx.files.internal("Image/Weapon/Light/chefKnife.png")));
        textures.put("[Item]Katana", new Texture(Gdx.files.internal("Image/Weapon/Medium/katana.png")));
        textures.put("[Item]Butcher Sword", new Texture(Gdx.files.internal("Image/Weapon/Heavy/butcherSword.png")));
        textures.put("[Item]Zweihander", new Texture(Gdx.files.internal("Image/Weapon/Heavy/Zweihander.png")));
        textures.put("[Item]Bow", new Texture(Gdx.files.internal("Image/Weapon/Light/bow.png")));

//Armor
        textures.put("[Item]Wizard Hat", new Texture(Gdx.files.internal("Image/Armor/Head/wizardHat.png")));

        textures.put("[Item]Iron Chestplate", new Texture(Gdx.files.internal("Image/Armor/Body/iron_chestplate.png")));
        textures.put("[Item]Iron Chestplate Dwarf", new Texture(Gdx.files.internal("Image/Armor/Body/iron_chestplateDwarf.png")));

        textures.put("[Item]Iron Leggings", new Texture(Gdx.files.internal("Image/Armor/Leg/iron_leggings.png")));
        textures.put("[Item]Iron Leggings Dwarf", new Texture(Gdx.files.internal("Image/Armor/Leg/ironLeggingsDwarf.png")));

        textures.put("[Item]Iron Helm", new Texture(Gdx.files.internal("Image/Armor/Head/iron_helm.png")));
        textures.put("[Item]Square Helmet", new Texture(Gdx.files.internal("Image/Armor/Head/SquareHelmet.png")));

        textures.put("[Item]Iron Boots", new Texture(Gdx.files.internal("Image/Armor/Feet/ironBoots.png")));
        textures.put("[Item]Iron Boots Dwarf", new Texture(Gdx.files.internal("Image/Armor/Feet/ironBootsDwarf.png")));

        textures.put("[Item]Iron Gauntlet", new Texture(Gdx.files.internal("Image/Armor/Arm/iron_gauntlet.png")));

        textures.put("[Item]Cloak", new Texture(Gdx.files.internal("Image/Armor/Shoulder/cloak.png")));
        textures.put("[Item]Cloak Dwarf", new Texture(Gdx.files.internal("Image/Armor/Shoulder/cloakDwarf.png")));
        textures.put("[Item]Cloak Back", new Texture(Gdx.files.internal("Image/Armor/Shoulder/cloakBack.png")));
        textures.put("[Item]Cloak Dwarf Back", new Texture(Gdx.files.internal("Image/Armor/Shoulder/cloakDwarfBack.png")));
        textures.put("[Item]Wizard Cloak", new Texture(Gdx.files.internal("Image/Armor/Shoulder/wizardCloak.png")));
        textures.put("[Item]Wizard Cloak Back", new Texture(Gdx.files.internal("Image/Armor/Shoulder/wizardCloakBack.png")));
        textures.put("[Item]Iron Pauldron", new Texture(Gdx.files.internal("Image/Armor/Shoulder/iron_pauldron.png")));

        //Animation
        textures.put("BA1", new Texture(Gdx.files.internal("Ani/Basic Attack/frame_001.png")));
        textures.put("BA2", new Texture(Gdx.files.internal("Ani/Basic Attack/frame_002.png")));
        textures.put("BA3", new Texture(Gdx.files.internal("Ani/Basic Attack/frame_003.png")));
        textures.put("BA4", new Texture(Gdx.files.internal("Ani/Basic Attack/frame_004.png")));
        textures.put("BA5", new Texture(Gdx.files.internal("Ani/Basic Attack/frame_005.png")));

        textures.put("[Sheet]SeveredBleed", new Texture(Gdx.files.internal("Ani/Effect/SeveredBleedSheet.png")));
        textures.put("[Sheet]Bleed", new Texture(Gdx.files.internal("Ani/Effect/BleedSheet.png")));
        textures.put("[Sheet]FireBall", new Texture(Gdx.files.internal("Ani/Effect/FireBall.png")));
        textures.put("[Sheet]Dodge", new Texture(Gdx.files.internal("Ani/Effect/Dodge.png")));
        textures.put("[Sheet]SelfHeal", new Texture(Gdx.files.internal("Ani/Effect/SelfHeal.png")));
        textures.put("[Sheet]Ignited", new Texture(Gdx.files.internal("Ani/Effect/Ignited.png")));
        textures.put("[Sheet]Thunderbolt", new Texture(Gdx.files.internal("Ani/Effect/thunderbolt.png")));
        textures.put("[Sheet]Iaido", new Texture(Gdx.files.internal("Ani/Effect/Iaido.png")));
        textures.put("[Sheet]Reflecting", new Texture(Gdx.files.internal("Ani/Effect/reflecting.png")));
        textures.put("[Sheet]Reflect", new Texture(Gdx.files.internal("Ani/Effect/reflect.png")));
        textures.put("[Sheet]STRBuff", new Texture(Gdx.files.internal("Ani/Effect/strBuffed.png")));
        textures.put("[Sheet]STRUnBuff", new Texture(Gdx.files.internal("Ani/Effect/strDebuffed.png")));
        textures.put("[Sheet]STRBuffActivate", new Texture(Gdx.files.internal("Ani/Effect/strBuffActivate.png")));
        textures.put("[Sheet]Thrust", new Texture(Gdx.files.internal("Ani/Effect/thrust.png")));
        textures.put("[Sheet]QuickSnap", new Texture(Gdx.files.internal("Ani/Effect/quickSnap.png")));
        textures.put("[Sheet]Revive", new Texture(Gdx.files.internal("Ani/Effect/revive.png")));
        textures.put("[Sheet]Staggered", new Texture(Gdx.files.internal("Ani/Effect/staggered.png")));
        textures.put("[Sheet]PenetrateArrow", new Texture(Gdx.files.internal("Ani/Effect/penetrateArrow.png")));
        textures.put("[Sheet]Waiting", new Texture(Gdx.files.internal("Ani/Effect/WaitingSheet.png")));
        textures.put("[Sheet]Block", new Texture(Gdx.files.internal("Ani/Effect/Shielded.png")));
        textures.put("[Sheet]PerfectBlock", new Texture(Gdx.files.internal("Ani/Effect/PerfectBlock.png")));

        //Move
        textures.put("[Sheet]StraightPunch", new Texture(Gdx.files.internal("Ani/Move/StraightPunch.png")));
        textures.put("[Sheet]Sweep", new Texture(Gdx.files.internal("Ani/Move/Sweep.png")));
        textures.put("[Sheet]Smash", new Texture(Gdx.files.internal("Ani/Move/Smash.png")));
        textures.put("[Sheet]ShootingArrow", new Texture(Gdx.files.internal("Ani/Move/shootingArrow.png")));
        textures.put("[Sheet]Fireball", new Texture(Gdx.files.internal("Ani/Move/fireBallCasting.png")));
        textures.put("[Sheet]ThunderboltMove", new Texture(Gdx.files.internal("Ani/Move/thunderbolt.png")));
        //UI
        textures.put("HealthGrayBar", new Texture(Gdx.files.internal("Image/UI/grayHealthBar.png")));
        textures.put("HealthBar", new Texture(Gdx.files.internal("Image/UI/healthBar.png")));
        textures.put("[Icon]Attack", new Texture(Gdx.files.internal("Image/UI/Icon/AttackIcon.png")));
        textures.put("[Icon]Skills", new Texture(Gdx.files.internal("Image/UI/Icon/SkillsIcon.png")));
        textures.put("[Icon]Waiting", new Texture(Gdx.files.internal("Image/UI/Icon/WaitingIcon.png")));
        textures.put("[Icon]Block", new Texture(Gdx.files.internal("Image/UI/Icon/Block.png")));
        textures.put("[Icon]Thrust", new Texture(Gdx.files.internal("Image/UI/Icon/SkillsIcon/ThrustIcon.png")));
        textures.put("[Icon]Thunderbolt", new Texture(Gdx.files.internal("Image/UI/Icon/SkillsIcon/ThunderboltIcon.png")));
        textures.put("[Icon]Fireball", new Texture(Gdx.files.internal("Image/UI/Icon/SkillsIcon/FireballIcon.png")));
        textures.put("[Icon]Iaido", new Texture(Gdx.files.internal("Image/UI/Icon/SkillsIcon/IaidoIcon.png")));
        textures.put("[Icon]Reflection", new Texture(Gdx.files.internal("Image/UI/Icon/SkillsIcon/Reflect.png")));
        textures.put("[Icon]Penetrate Arrow", new Texture(Gdx.files.internal("Image/UI/Icon/SkillsIcon/Penetrate_Arrow.png")));

        textures.put("[Icon]Smash", new Texture(Gdx.files.internal("Image/UI/Icon/MoveIcon/Smash.png")));
        textures.put("[Icon]Straight Punch", new Texture(Gdx.files.internal("Image/UI/Icon/MoveIcon/straightPunch.png")));
        textures.put("[Icon]Sweep", new Texture(Gdx.files.internal("Image/UI/Icon/MoveIcon/Sweep.png")));
        textures.put("[Icon]Shooting Arrow", new Texture(Gdx.files.internal("Image/UI/Icon/MoveIcon/shootingArrow.png")));

        textures.put("[Button]Generate", new Texture(Gdx.files.internal("Image/UI/Button/GenerateButton.png")));
        textures.put("[Button]Confirm", new Texture(Gdx.files.internal("Image/UI/Button/ConfirmButton.png")));
        textures.put("[Button]Reroll", new Texture(Gdx.files.internal("Image/UI/Button/RerollButton.png")));
        textures.put("[Button]Train", new Texture(Gdx.files.internal("Image/UI/Button/trainButton.png")));
        textures.put("[Button]Inventory", new Texture(Gdx.files.internal("Image/UI/Button/inventoryButton.png")));
        textures.put("[Button]Added", new Texture(Gdx.files.internal("Image/UI/Button/addedButton.png")));

        textures.put("[Button]Lower", new Texture(Gdx.files.internal("Image/UI/Button/lowerButton.png")));
        textures.put("[Button]Higher", new Texture(Gdx.files.internal("Image/UI/Button/higherButton.png")));

        textures.put("[Button]Back", new Texture(Gdx.files.internal("Image/UI/Button/backButton.png")));
        textures.put("[Button]Sell", new Texture(Gdx.files.internal("Image/UI/Button/sellButton.png")));
        textures.put("[Button]Buy", new Texture(Gdx.files.internal("Image/UI/Button/buyButton.png")));

        textures.put("[Button]ConfirmSell", new Texture(Gdx.files.internal("Image/UI/Button/confirmSell.png")));

        textures.put("[Button]Shop", new Texture(Gdx.files.internal("Image/UI/Button/shopButton.png")));
        textures.put("[Button]MagicShop", new Texture(Gdx.files.internal("Image/UI/Button/magicShopButton.png")));
        textures.put("[Button]Blacksmith", new Texture(Gdx.files.internal("Image/UI/Button/blacksmithButton.png")));
        textures.put("[Button]Mart", new Texture(Gdx.files.internal("Image/UI/Button/martButton.png")));

        textures.put("[Button]Adventure", new Texture(Gdx.files.internal("Image/UI/Button/adventurebuttn.png")));

        textures.put("[Button]NonEquip", new Texture(Gdx.files.internal("Image/UI/Icon/NonEquipIcon.png")));

        textures.put("[Button]ScrollKnob", new Texture(Gdx.files.internal("Image/UI/Button/scrollknob.png")));
        textures.put("[Button]Scroll", new Texture(Gdx.files.internal("Image/UI/Button/scroll.png")));

        //Dialogue
        textures.put("[Prologue]First", new Texture(Gdx.files.internal("Image/Dialogue/godEx.png")));
        textures.put("[Prologue]Second", new Texture(Gdx.files.internal("Image/Dialogue/godPlei.png")));
        textures.put("[Prologue]Third", new Texture(Gdx.files.internal("Image/Dialogue/godWant.png")));

        //Particle
        textures.put("[Particle]Text", new Texture(Gdx.files.internal("Image/Particle/TextParticle.png")));

        //ItemIcon
        textures.put("[ItemIcon]Iron Helm", new Texture(Gdx.files.internal("Image/ItemIcon/IronHelm.png")));
        textures.put("[ItemIcon]Zweihander", new Texture(Gdx.files.internal("Image/ItemIcon/Zweihander.png")));
        textures.put("[ItemIcon]Bow", new Texture(Gdx.files.internal("Image/ItemIcon/Bow.png")));
        textures.put("[ItemIcon]Katana", new Texture(Gdx.files.internal("Image/ItemIcon/katana.png")));
        textures.put("[ItemIcon]Straight Sword", new Texture(Gdx.files.internal("Image/ItemIcon/StraightSword.png")));
        textures.put("[ItemIcon]Wooden Staff", new Texture(Gdx.files.internal("Image/ItemIcon/WoodenStaff.png")));
        textures.put("[ItemIcon]Wizard Hat", new Texture(Gdx.files.internal("Image/ItemIcon/wizardHatIcon.png")));
        textures.put("[ItemIcon]Iron Chestplate", new Texture(Gdx.files.internal("Image/ItemIcon/ironChestPlate.png")));
        textures.put("[ItemIcon]Iron Boots", new Texture(Gdx.files.internal("Image/ItemIcon/ironBoots.png")));
        textures.put("[ItemIcon]Iron Leggings", new Texture(Gdx.files.internal("Image/ItemIcon/IronLeggings.png")));
        textures.put("[ItemIcon]Iron Gauntlet", new Texture(Gdx.files.internal("Image/ItemIcon/iron_gauntlet.png")));
        textures.put("[ItemIcon]Cloak", new Texture(Gdx.files.internal("Image/ItemIcon/cloak.png")));
        textures.put("[ItemIcon]Basic Magic Knowledge Book", new Texture(Gdx.files.internal("Image/ItemIcon/spellBookForBeginner.png")));
        textures.put("[ItemIcon]Iron Pauldron", new Texture(Gdx.files.internal("Image/ItemIcon/spellBookForBeginner.png")));
        textures.put("[ItemIcon]Square Helmet", new Texture(Gdx.files.internal("Image/ItemIcon/spellBookForBeginner.png")));

    }

    public Texture getTexture(String name){
        return textures.get(name);
    }

    private static AssetManager instance = null;
    public static AssetManager getInstance(){
        if(instance == null){
            instance = new AssetManager();
        }

        return instance;
    }

    public void dispose(){
        for(var t : instance.textures.values()){
            t.dispose();
        }

        skin.dispose();
    }

    public boolean textureContain(String name){ return textures.containsKey(name);}
}
