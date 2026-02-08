package com.s8.core.bohr.neodymium.demos.repo2;

import com.s8.meta.api.annotations.S8Field;
import com.s8.meta.api.annotations.S8ObjectType;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;


/**
 * 
 * 
 * 
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
@S8ObjectType(name = "my-object")
public class MyObject extends RepoS8Object {

	public @S8Field(name = "weight") double weight;	
	
	public @S8Field(name = "height") double height;	
	
	public @S8Field(name = "width") double width;	
	
	public @S8Field(name = "depth") double depth;	
	
	public MyObject() {
		super();
	}
	
	
	public void init() {
		weight = 2.0 * Math.random();
		height = 2.0 * Math.random();
		width = 2.0 * Math.random();
		depth = 2.0 * Math.random();
	}
	


	protected void variate() {
		if(Math.random() < 0.25) { weight = 2.0 * Math.random(); }
		if(Math.random() < 0.25) { height = 2.0 * Math.random(); }
		if(Math.random() < 0.25) { width = 2.0 * Math.random(); }
		if(Math.random() < 0.25) { depth = 2.0 * Math.random(); }
	}
	
	public static MyObject create() {
		MyObject obj = new MyObject();
		obj.init();
		return obj;
	}


}
