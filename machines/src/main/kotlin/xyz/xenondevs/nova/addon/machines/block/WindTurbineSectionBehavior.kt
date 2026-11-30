package xyz.xenondevs.nova.addon.machines.block

import org.bukkit.block.Block
import org.bukkit.inventory.ItemStack
import xyz.xenondevs.nova.addon.machines.registry.BlockStateProperties
import xyz.xenondevs.nova.addon.machines.registry.ContextParamTypes
import xyz.xenondevs.nova.addon.machines.registry.Items
import xyz.xenondevs.nova.context.Context
import xyz.xenondevs.nova.context.intention.BlockBreak
import xyz.xenondevs.nova.context.intention.BlockInteract
import xyz.xenondevs.nova.util.BlockUtils
import xyz.xenondevs.nova.world.InteractionResult
import xyz.xenondevs.nova.world.block.NovaBlockState
import xyz.xenondevs.nova.world.block.behavior.BlockBehavior
import xyz.xenondevs.nova.world.block.novaBlockState
import xyz.xenondevs.nova.world.block.novaTileEntity
import xyz.xenondevs.nova.world.item.createItemStack

object WindTurbineSectionBehavior : BlockBehavior {
    
    override fun use(block: Block, state: NovaBlockState, ctx: Context<BlockInteract>): InteractionResult {
        val basePos = block.getRelative(0, -state.getOrThrow(BlockStateProperties.TURBINE_SECTION) - 1, 0)
        val baseState = basePos.novaBlockState
        if (baseState != null) {
            val baseCtx = Context.intention(BlockInteract)
                .param(BlockInteract.BLOCK, basePos)
                .param(BlockInteract.BLOCK_STATE, baseState)
                .param(BlockInteract.SOURCE_ENTITY, ctx[BlockInteract.SOURCE_ENTITY])
                .param(BlockInteract.CLICKED_BLOCK_FACE, ctx[BlockInteract.CLICKED_BLOCK_FACE])
                .param(BlockInteract.HELD_ITEM_STACK, ctx[BlockInteract.HELD_ITEM_STACK])
                .param(BlockInteract.HELD_HAND, ctx[BlockInteract.HELD_HAND])
                .build()
            
            return basePos.novaTileEntity?.use(baseCtx) ?: InteractionResult.Pass
        }
        
        return InteractionResult.Pass
    }
    
    override fun handleBreak(block: Block, state: NovaBlockState, ctx: Context<BlockBreak>) {
        if (ctx[ContextParamTypes.WIND_TURBINE_RECURSIVE])
            return
        
        val basePos = block.getRelative(0, -state.getOrThrow(BlockStateProperties.TURBINE_SECTION) - 1, 0)
        
        for (i in 0..3) {
            val extraPos = basePos.getRelative(0, i, 0)
            if (extraPos == block)
                continue
            
            val sectionCtx = Context.intention(BlockBreak)
                .param(BlockBreak.BLOCK, extraPos)
                .param(BlockBreak.SOURCE_ENTITY, ctx[BlockBreak.SOURCE_ENTITY])
                .param(BlockBreak.SOURCE_TILE_ENTITY, ctx[BlockBreak.SOURCE_TILE_ENTITY])
                .param(BlockBreak.SOURCE_LOCATION, ctx[BlockBreak.SOURCE_LOCATION])
                .param(BlockBreak.TOOL_ITEM_STACK, ctx[BlockBreak.TOOL_ITEM_STACK])
                .param(BlockBreak.HELD_ITEM_STACK, ctx[BlockBreak.HELD_ITEM_STACK])
                .param(BlockBreak.BLOCK_DROPS, ctx[BlockBreak.BLOCK_DROPS])
                .param(BlockBreak.BLOCK_STORAGE_DROPS, ctx[BlockBreak.BLOCK_STORAGE_DROPS])
                .param(BlockBreak.BLOCK_BREAK_EFFECTS, ctx[BlockBreak.BLOCK_BREAK_EFFECTS])
                .param(ContextParamTypes.WIND_TURBINE_RECURSIVE, true)
                .build()
            BlockUtils.breakBlockNaturally(sectionCtx)
        }
    }
    
    override fun pickBlockCreative(block: Block, state: NovaBlockState, ctx: Context<BlockInteract>): ItemStack =
        Items.WIND_TURBINE.createItemStack()
    
}
