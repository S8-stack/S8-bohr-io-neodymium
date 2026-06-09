package com.s8.bohr.io.neodymium.types.structured;

import com.s8.bohr.io.neodymium.exceptions.NdIOException;
import com.s8.meta.api.flow.repository.objects.RepoS8Object;

/**
 * 
 *
 * @author Pierre Convert
 * Copyright (C) 2022, Pierre Convert. All rights reserved.
 * 
 */
public interface GraphCrawler {

	
	/**
	 * 
	 * @param object
	 * @throws NdIOException
	 */
	public void accept(RepoS8Object object) throws NdIOException;
	
	
}
