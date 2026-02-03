package com.springboot.model;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "cards")
public class Card {
    
    @Id
    private Long id;

    private String name;
    private String mana_cost; // 1(C)olorless, 2(Bk)lack, 1(W)hite, 1(R)ed, 1(G)reen, 1(B)lue
    private String card_supertype; // Legendary, Basic
    private String card_type; // creature, instant, sorcery, etc
    private String card_subtype; // otter, dragon, squirrel, etc
    private String rarity; // common, uncommon, rare, mythic
    private String flavour_text; // could be null
    private boolean is_foil; // true or false
    private String set_name; // bloomborrow, etc
    
    // === GETTERS AND SETTERS ===
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMana_cost() { return mana_cost; }
    public void setMana_cost(String mana_cost) { this.mana_cost = mana_cost; }

    public String getCard_supertype() { return card_supertype; }
    public void setCard_supertype(String card_supertype) { this.card_supertype = card_supertype; }

    public String getCard_type() { return card_type; }
    public void setCard_type(String card_type) { this.card_type = card_type; }

    public String getCard_subtype() { return card_subtype; }
    public void setCard_subtype(String card_subtype) { this.card_subtype = card_subtype; }

    public String getRarity() { return rarity; }
    public void setRarity(String rarity) { this.rarity = rarity; }

    public String getFlavour_text() { return flavour_text; }
    public void setFlavour_text(String flavour_text) { this.flavour_text = flavour_text; }

    public boolean isFoil() { return is_foil; }
    public void setFoil(boolean foil) { is_foil = foil; }

    public String getSet_name() { return set_name; }
    public void setSet_name(String set_name) { this.set_name = set_name; }

}
