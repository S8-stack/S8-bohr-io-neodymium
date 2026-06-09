package com.s8.bohr.io.neodymium.fields.objects;

import com.s8.bohr.io.neodymium.exceptions.NdIOException;
import com.s8.bohr.io.neodymium.fields.NdField;
import com.s8.bohr.io.neodymium.fields.NdFieldDelta;
import com.s8.bohr.io.neodymium.object.NdRef;
import com.s8.bohr.io.neodymium.types.structured.BuildScope;
import com.s8.meta.api.bytes.MemoryFootprint;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;


/**
 * 
 *
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public class S8RefNdFieldDelta extends NdFieldDelta {


	public final S8RefNdField field;

	public final NdRef<?> ref;


	/**
	 * 
	 * @param fieldCode
	 * @param field
	 * @param address
	 * @param slot
	 */
	public S8RefNdFieldDelta(S8RefNdField field, NdRef<?> ref) {
		super();
		this.field = field;
		this.ref = ref;
	}

	
	@Override
	public void consume(RepoS8Object object, BuildScope scope) throws NdIOException {
		field.handler.set(object, ref);
	}

	
	@Override
	public NdField getField() { 
		return field;
	}


	@Override
	public void computeFootprint(MemoryFootprint weight) {
		weight.reportBytes(1 + ref.address.length() + 8);
	}

}


