package com.s8.bohr.io.neodymium.fields.arrays;


import com.s8.bohr.io.neodymium.exceptions.NdIOException;
import com.s8.bohr.io.neodymium.fields.primitives.PrimitiveNdField;
import com.s8.bohr.io.neodymium.handlers.NdHandler;
import com.s8.bohr.io.neodymium.properties.NdFieldProperties;


/**
 * 
 *
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public abstract class PrimitiveArrayNdField extends PrimitiveNdField {

	/**
	 * 
	 * @param name
	 * @param handler
	 */
	public PrimitiveArrayNdField(int ordinal, NdFieldProperties properties, NdHandler handler) {
		super(ordinal, properties, handler);
	}

	
	/**
	 * 
	 * @param object
	 * @param array
	 * @throws LthSerialException
	 */
	public void setValue(Object object, Object array) throws NdIOException {
		handler.set(object, array);
	}


}
