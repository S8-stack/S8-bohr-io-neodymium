package com.s8.bohr.io.neodymium.fields.primitives;

import com.s8.bohr.io.neodymium.exceptions.NdIOException;
import com.s8.bohr.io.neodymium.fields.NdField;
import com.s8.bohr.io.neodymium.fields.NdFieldDelta;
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
public class DoubleNdFieldDelta extends NdFieldDelta {



	public final DoubleNdField field;

	public final double value;

	public DoubleNdFieldDelta(DoubleNdField field, double value) {
		super();
		this.field = field;
		this.value = value;
	}
	

	@Override
	public void consume(RepoS8Object object, BuildScope scope) throws NdIOException {
		field.handler.setDouble(object, value);
	}


	@Override
	public void computeFootprint(MemoryFootprint weight) {
		weight.reportBytes(8);
	}


	@Override
	public NdField getField() { 
		return field;
	}


}
