package com.s8.bohr.io.neodymium.types;

public abstract class NdType {
	

	/**
	 * 
	 */
	protected final Class<?> baseType;
	
	



	/**
	 * <p><b>/!\ WARNING </b></p>
	 * code for serialization / deserialization
	 */
	public String frozenName;



	public NdType(Class<?> baseType) {
		super();
		this.baseType = baseType;
		
	}



	public String getFrozenName() {
		return frozenName;
	}



	public Class<?> getBaseType() {
		return baseType;
	}



	public abstract void DEBUG_print(String string);
	

}
