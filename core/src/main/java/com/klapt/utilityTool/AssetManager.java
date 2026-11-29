package com.klapt.utilityTool;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import lombok.Getter;

import java.util.HashMap;

public class AssetManager {
    HashMap<String, Texture> textures = new HashMap<>();
    @Getter
    Skin skin = new Skin(Gdx.files.internal("uiskin.json"));
    String VIETNAMESE_CHARS = FreeTypeFontGenerator.DEFAULT_CHARS
        + "“”‘’—–…•«»°×÷©™"
        + "aáàảãạăắằẳẵặâấầẩẫậeéèẻẽẹêếềểễệiíìỉĩịoóòỏõọôốồổỗộơớờởỡợuúùủũụưứừửữựyýỳỷỹỵđ"
        + "AÁÀẢÃẠĂẮẰẲẴẶÂẤẦẨẪẬEÉÈẺẼẸÊẾỀỂỄỆIÍÌỈĨỊOÓÒỎÕỌÔỐỒỔỖỘƠỚỜỞỠỢUÚÙỦŨỤƯỨỪỬỮỰYÝỲỶỸỴĐ";
    FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("Font/VT323-Regular.ttf"));
    FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();

    private AssetManager(){
        getAllTexture();

        loadFont();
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
        textures.put("[BG]Edgarth", new Texture(Gdx.files.internal("Background/Edgarth.png")));
        textures.put("[UI]Training", new Texture(Gdx.files.internal("Background/TrainImage.png")));
        textures.put("Bone", new Texture(Gdx.files.internal("Entity/bone.png")));

        //Item
        textures.put("Straight Sword", new Texture(Gdx.files.internal("Image/Weapon/Medium/straightSword.png")));
        textures.put("Wooden Staff", new Texture(Gdx.files.internal("Image/Weapon/Super Light/woodenStaff.png")));
        textures.put("Chef's Knife", new Texture(Gdx.files.internal("Image/Weapon/Light/chefKnife.png")));
        textures.put("Katana", new Texture(Gdx.files.internal("Image/Weapon/Medium/katana.png")));
        textures.put("Butcher Sword", new Texture(Gdx.files.internal("Image/Weapon/Heavy/butcherSword.png")));
        textures.put("Zweihander", new Texture(Gdx.files.internal("Image/Weapon/Heavy/Zweihander.png")));
        textures.put("Bow", new Texture(Gdx.files.internal("Image/Weapon/Light/bow.png")));


        //Armor
        textures.put("Wizard Hat", new Texture(Gdx.files.internal("Image/Armor/Head/wizardHat.png")));
        textures.put("Iron Chestplate", new Texture(Gdx.files.internal("Image/Armor/Body/iron_chestplate.png")));
        textures.put("Iron Leggings", new Texture(Gdx.files.internal("Image/Armor/Leg/iron_leggings.png")));
        textures.put("Iron Leggings Dwarf", new Texture(Gdx.files.internal("Image/Armor/Leg/ironLeggingsDwarf.png")));
        textures.put("Iron Helm", new Texture(Gdx.files.internal("Image/Armor/Head/iron_helm.png")));
        textures.put("Iron Boots", new Texture(Gdx.files.internal("Image/Armor/Feet/ironBoots.png")));
        textures.put("Iron Gauntlet", new Texture(Gdx.files.internal("Image/Armor/Arm/iron_gauntlet.png")));
        textures.put("Cloak", new Texture(Gdx.files.internal("Image/Armor/Shoulder/cloak.png")));
        textures.put("Cloak Dwarf", new Texture(Gdx.files.internal("Image/Armor/Shoulder/cloakDwarf.png")));
        textures.put("Wizard Cloak", new Texture(Gdx.files.internal("Image/Armor/Shoulder/wizardCloak.png")));

        //Animation
        textures.put("BA1", new Texture(Gdx.files.internal("Ani/Basic Attack/frame_001.png")));
        textures.put("BA2", new Texture(Gdx.files.internal("Ani/Basic Attack/frame_002.png")));
        textures.put("BA3", new Texture(Gdx.files.internal("Ani/Basic Attack/frame_003.png")));
        textures.put("BA4", new Texture(Gdx.files.internal("Ani/Basic Attack/frame_004.png")));
        textures.put("BA5", new Texture(Gdx.files.internal("Ani/Basic Attack/frame_005.png")));

        textures.put("SeveredBleedSheet", new Texture(Gdx.files.internal("Ani/Effect/SeveredBleedSheet.png")));
        textures.put("BleedSheet", new Texture(Gdx.files.internal("Ani/Effect/BleedSheet.png")));
        textures.put("FireBallSheet", new Texture(Gdx.files.internal("Ani/Effect/FireBall.png")));
        textures.put("DodgeSheet", new Texture(Gdx.files.internal("Ani/Effect/Dodge.png")));
        textures.put("SelfHealSheet", new Texture(Gdx.files.internal("Ani/Effect/SelfHeal.png")));
        textures.put("IgnitedSheet", new Texture(Gdx.files.internal("Ani/Effect/Ignited.png")));
        textures.put("ThunderboltSheet", new Texture(Gdx.files.internal("Ani/Effect/thunderbolt.png")));
        textures.put("IaidoSheet", new Texture(Gdx.files.internal("Ani/Effect/Iaido.png")));
        textures.put("ReflectingSheet", new Texture(Gdx.files.internal("Ani/Effect/reflecting.png")));
        textures.put("ReflectSheet", new Texture(Gdx.files.internal("Ani/Effect/reflect.png")));
        textures.put("STRBuffSheet", new Texture(Gdx.files.internal("Ani/Effect/strBuffed.png")));
        textures.put("STRUnBuffSheet", new Texture(Gdx.files.internal("Ani/Effect/strDebuffed.png")));
        textures.put("STRBuffActivateSheet", new Texture(Gdx.files.internal("Ani/Effect/strBuffActivate.png")));
        textures.put("ThrustSheet", new Texture(Gdx.files.internal("Ani/Effect/thrust.png")));
        textures.put("QuickSnapSheet", new Texture(Gdx.files.internal("Ani/Effect/quickSnap.png")));
        textures.put("ReviveSheet", new Texture(Gdx.files.internal("Ani/Effect/revive.png")));
        textures.put("StaggeredSheet", new Texture(Gdx.files.internal("Ani/Effect/staggered.png")));
        textures.put("PenetrateArrowSheet", new Texture(Gdx.files.internal("Ani/Effect/penetrateArrow.png")));
        textures.put("WaitingSheet", new Texture(Gdx.files.internal("Ani/Effect/WaitingSheet.png")));
        textures.put("BlockSheet", new Texture(Gdx.files.internal("Ani/Effect/Shielded.png")));
        textures.put("PerfectBlockSheet", new Texture(Gdx.files.internal("Ani/Effect/PerfectBlock.png")));

        //Move
        textures.put("StraightPunchSheet", new Texture(Gdx.files.internal("Ani/Move/StraightPunch.png")));
        textures.put("SweepSheet", new Texture(Gdx.files.internal("Ani/Move/Sweep.png")));
        textures.put("SmashSheet", new Texture(Gdx.files.internal("Ani/Move/Smash.png")));
        textures.put("ShootingArrowSheet", new Texture(Gdx.files.internal("Ani/Move/shootingArrow.png")));
        textures.put("FireballSheet", new Texture(Gdx.files.internal("Ani/Move/fireBallCasting.png")));
        textures.put("ThunderboltMoveSheet", new Texture(Gdx.files.internal("Ani/Move/thunderbolt.png")));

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
        textures.put("[Button]Shop", new Texture(Gdx.files.internal("Image/UI/Button/shopButton.png")));
        textures.put("[Button]Adventure", new Texture(Gdx.files.internal("Image/UI/Button/adventurebuttn.png")));

        textures.put("[Button]NonEquip", new Texture(Gdx.files.internal("Image/UI/Icon/NonEquipIcon.png")));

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
        textures.put("[ItemIcon]Spell Book For Beginner", new Texture(Gdx.files.internal("Image/ItemIcon/spellBookForBeginner.png")));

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
