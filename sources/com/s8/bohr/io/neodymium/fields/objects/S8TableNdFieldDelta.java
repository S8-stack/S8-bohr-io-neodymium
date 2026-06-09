package com.s8.bohr.io.neodymium.fields.objects;

import com.s8.bohr.atom.S8Table;
import com.s8.bohr.io.neodymium.exceptions.NdIOException;
import com.s8.bohr.io.neodymium.fields.NdField;
import com.s8.bohr.io.neodymium.fields.NdFieldDelta;
import com.s8.bohr.io.neodymium.types.structured.BuildScope;
import com.s8.meta.api.bytes.MemoryFootprint;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;



/**
 * 
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public class S8TableNdFieldDelta extends NdFieldDelta {


	public final S8TableNdField field;

	
	public S8Table<?> table;


	/**
	 * 
	 * @param fieldCode
	 * @param field
	 * @param value
	 */
	public S8TableNdFieldDelta(S8TableNdField field, S8Table<?> table) {
		super();
		this.field = field;
		this.table = table;
	}



	@Override
	public void consume(RepoS8Object object, BuildScope scope) throws NdIOException {
		field.handler.set(object, table);
	}


	@Override
	public NdField getField() { 
		return field;
	}

	
	@Override
	public void computeFootprint(MemoryFootprint weight) {
		weight.reportBytes(1 + table.address.length() + 8);
	}

}
