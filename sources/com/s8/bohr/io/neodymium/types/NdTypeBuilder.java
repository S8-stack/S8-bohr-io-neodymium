package com.s8.bohr.io.neodymium.types;

public abstract class NdTypeBuilder {
	


	protected final Class<?> baseType;

	protected final boolean isVerbose;

	


	protected String frozenName;



	protected boolean isBuildable = false;



	public NdTypeBuilder(Class<?> type, boolean isVerbose) {
		super();

		this.baseType = type;
		this.isVerbose = isVerbose;
	}


}
