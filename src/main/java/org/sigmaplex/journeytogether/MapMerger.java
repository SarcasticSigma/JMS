package org.sigmaplex.journeytogether;

import org.jetbrains.annotations.NotNull;

public class MapMerger {
    private Map root;
    private Map[] maps;

    MapMerger(@NotNull Map root, @NotNull Map[] maps){
        if(maps.length == 0) {
            throw new IllegalArgumentException("Maps must have at least one element");
        }
        this.root = root;
        this.maps = maps;
    }
    public Map execute(){
        for(Map m : maps) {
            this.root.append(m);
        }

        return root;
    }
}
