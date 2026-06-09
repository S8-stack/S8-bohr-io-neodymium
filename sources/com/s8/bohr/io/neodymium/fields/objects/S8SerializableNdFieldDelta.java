package com.s8.bohr.io.neodymium.fields.objects;

import com.s8.bohr.io.neodymium.exceptions.NdIOException;
import com.s8.bohr.io.neodymium.fields.NdField;
import com.s8.bohr.io.neodymium.fields.NdFieldDelta;
import com.s8.bohr.io.neodymium.types.structured.BuildScope;
import com.s8.meta.api.bytes.MemoryFootprint;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;
import com.s8.meta.api.serial.S8Serializable;


/**
 * 
 *
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public class S8SerializableNdFieldDelta<T extends S8Serializable> extends NdFieldDelta {
	
	
	public final S8SerializableNdField<T> field;
	
	public final S8Serializable value;

	
	
	public S8SerializableNdFieldDelta(S8SerializableNdField<T> field, S8Serializable value) {
		super();
		this.field = field;
		this.value = value;
	}

	@Override
	public void consume(RepoS8Object object, BuildScope scope) throws NdIOException {
		field.handler.set(object, value);
	}
	
	
	@Override
	public NdField getField() { 
		return field;
	}
	
	
	@Override
	public void computeFootprint(MemoryFootprint weight) {
		if(value!=null) {
			weight.reportInstance();
			weight.reportBytes(value.computeFootprint());	
		}
	}

}
