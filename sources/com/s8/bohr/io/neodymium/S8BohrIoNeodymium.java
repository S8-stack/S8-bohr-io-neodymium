package com.s8.bohr.io.neodymium;

import com.s8.api.S8;
import com.s8.api.meta.S8Module;

/**
 * 
 */
public class S8BohrIoNeodymium {

	public final static S8Module MODULE = S8.MODULE_FACTORY.create("S8/S8-bohr-io-neodymium", S8BohrIoNeodymium.class, _ -> {
		//params.setWebSources("S8-core-io-xml");
	});
}
