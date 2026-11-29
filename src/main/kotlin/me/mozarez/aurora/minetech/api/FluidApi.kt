package me.mozarez.aurora.minetech.api

import me.mozarez.aurora.minetech.MineTech.Companion.instance
import me.mozarez.aurora.minetech.core.managers.Fluid
import net.momirealms.craftengine.core.util.Key

interface FluidApi {

    companion object {
        fun get(): FluidApi = instance.getFluidManager()
    }

    fun getInternalFluid(fluidId: String) : Fluid
    fun getFluid(fluidId: Key)            : Fluid?

}