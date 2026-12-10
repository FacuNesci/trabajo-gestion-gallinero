package com.gallinero.factory;

import com.gallinero.strategy.CurvaLohmannBrownStrategy;
import com.gallinero.strategy.CurvaPosturaStrategy;

public class LohmannBrownCreator extends CurvaPosturaCreator{

    @Override
    public CurvaPosturaStrategy crearCurvaPostura() {
        return new CurvaLohmannBrownStrategy();
    }
    
}
