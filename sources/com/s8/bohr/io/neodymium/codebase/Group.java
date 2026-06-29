package com.s8.bohr.io.neodymium.codebase;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

import com.s8.bohr.io.neodymium.types.NdType;

public class Group<T extends NdType> {
	

	
	
	/**
	 * 
	 */
	final Map<String, T> typesByFrozenName;
	
	
	final Map<String, T> typesByRuntimeName;
	
	
	/**
	 * Note that types length is not equal to nTypes
	 */
	T[] typesByCode;
 	
	
	/**
	 * 
	 */
	int nTypes;
	
	int highestTypeCode = 0;
	
	
	public final boolean isVerbose;

	/**
	 * 
	 * @param typesContext
	 */
	public Group(boolean isVerbose) {
		super();
		
		this.isVerbose = isVerbose;
		
		typesByFrozenName = new HashMap<>();
		
		typesByRuntimeName = new HashMap<>();
		
	}

	
	public boolean isVerbose() {
		return isVerbose;
	}
	
	void put(T type){
		
		typesByFrozenName.put(type.getFrozenName(), type);
		
		typesByRuntimeName.put(type.getBaseType().getName(), type);
	}

	
	/**
	 * (Persistency side)
	 * @param name
	 * @return
	 */
	public T getTypeByFrozenName(String name) {
		return typesByFrozenName.get(name);
	}
	
	
	/**
	 * (Runtime side)
	 * @param name
	 * @return
	 */
	public T getTypeByRuntimeName(String name) {
		return typesByRuntimeName.get(name);
	}
		
	
	/**
	 * (Runtime side)
	 * @param outboundTypeName
	 * @return
	 */
	public T getTypeByCode(int code) {
		return typesByCode[code];
	}

	/**
	 * Traverse all types
	 * (Compilation time only)
	 * @param consumer
	 */
	public void forEachObjectType(BiConsumer<String, T> consumer) {
		typesByFrozenName.forEach(consumer);
	}
	



	public boolean isTypeKnown(Class<?> type) {
		return typesByRuntimeName.containsKey(type.getName());
	}

	/**
	 * 
	 * @param prototype
	 * @return
	 * @throws IOException 
	 */
	public T getType(Object object) {
		return typesByRuntimeName.get(object.getClass().getName());
	}

	


	public void DEBUG_print() {
		typesByFrozenName.forEach((_, type) -> type.DEBUG_print(""));
	}
	
}
