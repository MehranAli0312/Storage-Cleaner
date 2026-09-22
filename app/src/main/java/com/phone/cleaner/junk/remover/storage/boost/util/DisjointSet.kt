package com.phone.cleaner.junk.remover.storage.boost.util

import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile

class DisjointSet(size: Int) {

    private val parent = IntArray(size) { it }

    fun find(index: Int): Int {
        var root = index
        while (parent[root] != root) {
            parent[root] = parent[parent[root]]
            root = parent[root]
        }
        return root
    }

    fun union(first: Int, second: Int) {
        val rootA = find(first)
        val rootB = find(second)
        if (rootA != rootB) parent[rootB] = rootA
    }
}

fun DisjointSet.toDuplicateGroups(files: List<MediaFile>): List<DuplicateGroup> {
    val grouped = mutableMapOf<Int, MutableList<MediaFile>>()
    files.forEachIndexed { index, file ->
        grouped.getOrPut(find(index)) { mutableListOf() }.add(file)
    }

    return grouped.values
        .filter { it.size > 1 }
        .map { groupFiles -> DuplicateGroup(groupFiles.sortedByDescending { it.sizeInBytes }) }
        .sortedByDescending { it.totalSizeInBytes }
}
