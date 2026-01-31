package org.sigmaplex.journeytogether.core;
import org.sigmaplex.journeytogether.map.Map;

import java.util.UUID;

public class Player {
    private UUID uuid;
    private Map map;
    private Team team;
    Player(UUID uuid){
        this.uuid = uuid;
        this.map = new Map();
        this.team = new Team();
    }

    public Team getTeam(){
        return this.team;
    }

    public Map getMap() {
        return this.map;
    }
}
