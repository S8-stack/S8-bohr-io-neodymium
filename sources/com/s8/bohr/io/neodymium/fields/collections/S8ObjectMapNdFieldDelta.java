package com.s8.bohr.io.neodymium.fields.collections;

import java.util.HashMap;
import java.util.Map;

import com.s8.bohr.io.neodymium.exceptions.NdIOException;
import com.s8.bohr.io.neodymium.fields.NdField;
import com.s8.bohr.io.neodymium.fields.NdFieldDelta;
import com.s8.bohr.io.neodymium.types.structured.BuildScope;
import com.s8.bohr.io.neodymium.types.structured.BuildScope.Binding;
import com.s8.meta.api.bytes.MemoryFootprint;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;




/**
 * <p> Internal object ONLY</p>
 *
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public class S8ObjectMapNdFieldDelta<T extends RepoS8Object> extends NdFieldDelta {

	
	public final S8ObjectMapNdField<T> field;
	
	public final String[] itemKeys;
	
	public final String[] itemIdentifiers;

	/**
	 * 
	 * @param field
	 * @param indices
	 */
	public S8ObjectMapNdFieldDelta(S8ObjectMapNdField<T> field, String[] itemKeys, String[] itemIdentifiers) {
		super();
		this.field = field;
		this.itemKeys = itemKeys;
		this.itemIdentifiers = itemIdentifiers;
	}


	public @Override NdField getField() { return field; }


	@Override
	public void consume(RepoS8Object object, BuildScope scope) throws NdIOException {

		if(itemIdentifiers != null) {
			int n = itemIdentifiers.length;
			Map<String, T> map = new HashMap<>(n);

			scope.appendBinding(new Binding() {
				@SuppressWarnings("unchecked")
				@Override
				public void resolve(BuildScope scope) throws NdIOException {
					for(int index = 0; index < n; index++) {
						String key = itemKeys[index];
						String id = itemIdentifiers[index];
						if(id != null) {
							map.put(key, (T) scope.retrieveObject(id));
						}
						else {
							map.put(key, null);
						}
					}
				}
			});	
			field.handler.set(object, map);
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
