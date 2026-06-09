package com.s8.bohr.io.neodymium.object;

import com.s8.meta.api.flow.repository.objects.RepoS8Object;
import com.s8.meta.api.flow.repository.objects.RepoS8Vertex;
import com.s8.meta.api.flow.repository.objects.RepoS8VertexFactory;

public class NdVertexFactory implements RepoS8VertexFactory {

	@Override
	public RepoS8Vertex createRepoS8Vertex(RepoS8Object object) {
		return new NdVertex(object);
	}

}
