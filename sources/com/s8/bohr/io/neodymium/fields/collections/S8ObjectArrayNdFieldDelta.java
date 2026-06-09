package com.s8.bohr.io.neodymium.fields.collections;

import java.lang.reflect.Array;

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
public class S8ObjectArrayNdFieldDelta extends NdFieldDelta {

	
	
	public final S8ObjectArrayNdField field;
	
	public final String[] itemIdentifiers;

	/**
	 * 
	 * @param field
	 * @param indices
	 */
	public S8ObjectArrayNdFieldDelta(S8ObjectArrayNdField field, String[] indices) {
		super();
		this.field = field;
		this.itemIdentifiers = indices;
	}
	

	@Override
	public NdField getField() { 
		return field;
	}

	
	@Override
	public void consume(RepoS8Object object, BuildScope scope) throws NdIOException {

		if(itemIdentifiers!=null) {
			
			scope.appendBinding(new BuildScope.Binding() {
				@Override
				public void resolve(BuildScope scope) throws NdIOException {
					int n = itemIdentifiers.length;
					Object array = Array.newInstance(field.componentType, n);
					for(int index = 0; index < n; index++) {
						String id = itemIdentifiers[index];
						Array.set(array, index, id != null ? scope.retrieveObject(id) : null);
					}
					field.handler.set(object, array);
				}
			});	
			
		}
		else {
			field.handler.set(object, null);
		}
	}


	@Override
	public void computeFootprint(MemoryFootprint weight) {
		if(itemIdentifiers!=null) {
			weight.reportInstance();
			weight.reportReferences(itemIdentifiers.length);	
		}
	}


}
