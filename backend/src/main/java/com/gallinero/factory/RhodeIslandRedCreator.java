package com.gallinero.factory;

import com.gallinero.strategy.CurvaPosturaStrategy;
import com.gallinero.strategy.CurvaRhodeIslandRedStrategy;

public class RhodeIslandRedCreator extends CurvaPosturaCreator{

    @Override
    public CurvaPosturaStrategy crearCurvaPostura() {
        return new CurvaRhodeIslandRedStrategy();
    }
    
}
