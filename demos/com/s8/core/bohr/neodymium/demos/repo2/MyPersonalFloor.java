package com.s8.core.bohr.neodymium.demos.repo2;

import java.util.HashMap;
import java.util.Map;

import com.s8.meta.api.annotations.S8Field;
import com.s8.meta.api.annotations.S8ObjectType;


/**
 * 
 * 
 * 
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
@S8ObjectType(name = "my-personal-floor")
public class MyPersonalFloor extends MyFloor {

	public @S8Field(name = "elements") Map<String, MyObject> elements;
	
	
	public MyPersonalFloor() {
		super();
	}
	
	
	@Override
	public void init() {
		if(Math.random() < 0.5) {
			int n = (int) (Math.random()*12) + 4;
			elements = new HashMap<>(n);
			for(int i=0; i<n; i++) {
				String key = "key_" + i + "_" + ((int) (1e6*Math.random()));
				elements.put(key, MyObject.create());
			}	
		}
		else {
			elements = null;
		}
		
	}
	


	@Override
	protected void variate() {
		if(elements != null) {
			elements.forEach((_, obj) -> obj.variate());
		}
	}
	
	public static MyPersonalFloor create() {
		MyPersonalFloor floor = new MyPersonalFloor();
		floor.init();
		return floor;
	}


}
