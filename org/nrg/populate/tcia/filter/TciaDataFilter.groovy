package org.nrg.populate.tcia.filter

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import org.nrg.populate.tcia.TciaFilterable

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes([
    @JsonSubTypes.Type(value = StudiesWithModality, name = 'studiesWithModality')
])
abstract class TciaDataFilter<X extends TciaFilterable> {

    abstract void filter(List<X> filterables)

}
