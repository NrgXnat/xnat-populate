package org.nrg.populate.tcia.filter

class TciaFilterRegistry {

    public static final Map<String, Class<TciaDataFilter>> FILTERS = readFilters()

    static TciaDataFilter find(String key) {
        final Class<TciaDataFilter> found = FILTERS.get(key)
        (found == null) ? null : found.newInstance()
    }

    private static Map<String, Class<TciaDataFilter>> readFilters() {
        final Map<String, Class<TciaDataFilter>> filters = [:]
        readKey(filters, StudiesWithModality)
        filters
    }

    private static void readKey(Map<String, Class<TciaDataFilter>> map, Class<TciaDataFilter> filter) {
        map << [(filter.newInstance().filterKey()) : filter]
    }
    
}
