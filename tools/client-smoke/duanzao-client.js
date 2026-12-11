// Copy only to the isolated duanzao QA profile's kubejs/client_scripts directory.
// A normal render loop drives this single-player check. Each capture uses Minecraft's framebuffer.
(() => {
    let tick = 0
    let finished = false
    const run = Date.now()
    const Workbench = Java.loadClass('io.github.vitech.pinkkicore.forge.client.GuabaWorkbenchScreen')
    const Guide = Java.loadClass('io.github.vitech.pinkkicore.forge.client.guide.GuideScreen')
    const Recipes = Java.loadClass('mezz.jei.gui.recipes.RecipesGui')
    const Screenshot = Java.loadClass('net.minecraft.client.Screenshot')
    const KeyMapping = Java.loadClass('net.minecraft.client.KeyMapping')
    const Hooks = Java.loadClass('net.minecraftforge.client.ForgeHooksClient')

    function capture(mc, name) {
        Screenshot.grab(mc.gameDirectory, 'pkqa-' + run + '-' + name + '.png', mc.getMainRenderTarget(),
            message => console.info('PKQA_FRAME ' + name + ' ' + message.getString()))
    }

    function describe(mc) {
        if (!mc.screen) return 'world'
        if (mc.screen instanceof Workbench) return 'GuabaWorkbenchScreen'
        if (mc.screen instanceof Guide) return 'GuideScreen'
        if (mc.screen instanceof Recipes) return 'RecipesGui'
        return String(mc.screen)
    }

    function closeScreen(mc) {
        if (mc.screen) mc.screen.onClose()
    }

    function use(mc) {
        KeyMapping.click(mc.options.keyUse.getKey())
    }

    function click(mc, x, y) {
        let screen = mc.screen
        if (!Hooks.onScreenMouseClickedPre(screen, x, y, 0)) {
            Hooks.onScreenMouseClickedPost(screen, x, y, 0, screen.mouseClicked(x, y, 0))
        }
        if (mc.screen === screen && !Hooks.onScreenMouseReleasedPre(screen, x, y, 0)) {
            Hooks.onScreenMouseReleasedPost(screen, x, y, 0, screen.mouseReleased(x, y, 0))
        }
    }

    function inspectIntegrations(mc) {
        let curios = Java.loadClass('top.theillusivec4.curios.api.CuriosApi')
        let bracelet = mc.player.getInventory().getItem(1)
        let accepted = curios.getItemStackSlots(bracelet, mc.player)
        let inventory = curios.getCuriosInventory(mc.player).resolve().get()
        for (let slot of ['bracelet', 'pinkki']) {
            let handler = inventory.getStacksHandler(slot)
            let usable = handler.isPresent() && handler.get().getSlots() > 0 && accepted.containsKey(slot)
            console.info('PKQA_CURIOS ' + bracelet.id + ' ' + slot + ' ' + usable)
        }
        let manager = Java.loadClass('se.mickelus.tetra.data.DataManager')
        let materials = manager.instance.materialData.getData().values().iterator()
        let keys = []
        while (materials.hasNext()) {
            let key = String(materials.next().key)
            if (key.startsWith('pinkkicore_')) keys.push(key)
        }
        console.info('PKQA_TETRA ' + keys.sort().join(','))
    }

    ClientEvents.tick(() => {
        let mc = Client
        if (finished || !mc.player || !mc.getSingleplayerServer()) return
        if (!String(mc.gameDirectory).endsWith('/duanzao/game')) return
        tick++
        try {
            if (tick === 20) {
                console.info('PKQA_BEGIN ' + describe(mc))
                if (mc.player.isDeadOrDying()) mc.player.respawn()
                else closeScreen(mc)
            }
            if (tick === 60) {
                closeScreen(mc)
                mc.player.getInventory().selected = 8
            }
            if (tick === 180) inspectIntegrations(mc)
            if (tick === 220) {
                console.info('PKQA_STAGE_VIEW ' + describe(mc) + ' ' + mc.player.getY())
                capture(mc, 'stage')
                use(mc)
            }
            if (tick === 260) {
                console.info('PKQA_WORKBENCH ' + describe(mc))
                capture(mc, 'workbench')
                if (mc.screen instanceof Workbench) {
                    let stack = mc.screen.getMenu().getSlot(2).getItem()
                    console.info('PKQA_OUTPUT ' + stack.id + ' ' + stack.getCount())
                    click(mc, mc.screen.getGuiLeft() + 89, mc.screen.getGuiTop() + 62)
                }
            }
            if (tick === 300) {
                console.info('PKQA_JEI ' + describe(mc))
                capture(mc, 'jei')
                closeScreen(mc)
            }
            if (tick === 320) {
                closeScreen(mc)
                mc.player.getInventory().selected = 7
            }
            if (tick === 360 || tick === 480 || tick === 600) capture(mc, 'boss-' + tick)
            if (tick === 610) mc.player.getInventory().selected = 0
            if (tick === 630) use(mc)
            if (tick === 670) {
                console.info('PKQA_GUIDE ' + describe(mc))
                capture(mc, 'guide')
                if (mc.screen instanceof Guide) {
                    // Position measured on this profile. Verify the item before delivering the click.
                    let x = mc.screen.width * 254 / 620
                    let y = mc.screen.height * 181 / 387
                    let target = mc.screen.itemAt(x, y)
                    if (target.isPresent()) {
                        let item = target.get().stack().id
                        console.info('PKQA_GUIDE_TARGET ' + item)
                        if (String(item) === 'pinkkicore:guide_book') click(mc, x, y)
                    }
                }
            }
            if (tick === 690) {
                console.info('PKQA_GUIDE_AFTER_CLICK ' + describe(mc))
                capture(mc, 'after-guide-click')
                closeScreen(mc)
            }
            if (tick === 700) {
                closeScreen(mc)
            }
            if (tick === 710) {
                console.info('PKQA_END ' + describe(mc))
                finished = true
                mc.stop()
            }
        } catch (error) {
            console.error('PKQA_STEP_ERROR ' + tick + ' ' + error)
            if (tick >= 710) finished = true
        }
    })
})()
