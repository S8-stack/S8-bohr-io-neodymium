package com.s8.bohr.io.neodymium.types.serialized;


import com.s8.bohr.io.neodymium.types.NdType;
import com.s8.meta.api.serial.S8SerialPrototype;
import com.s8.meta.api.serial.S8Serializable;


/**
 * 
 *
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public class NdSerialType<T extends S8Serializable> extends NdType {

	
	public S8SerialPrototype<T> prototype;
	

	public NdSerialType(Class<?> baseType) {
		super(baseType);
	}
	
	


	public Class<?> getBaseType(){
		return baseType;
	}

	public String getFrozenName() {
		return frozenName;
	}

	public String getRuntimeName() {
		return baseType.getName();
	}

	@Override
	public void DEBUG_print(String indent) {
		System.out.println(indent+"S8Serial Type, name = "+getFrozenName());
	}

}
