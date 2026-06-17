const fs = require('fs')
const path = require('path')
const puppeteer = require('puppeteer-core')

const FRONTEND = 'http://127.0.0.1:5173'
const EDGE_PATH = 'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe'
const OUTPUT_DIR = path.resolve(__dirname, '..', 'screenshots')

fs.mkdirSync(OUTPUT_DIR, { recursive: true })

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

async function gotoStable(page, url) {
  await page.goto(url, { waitUntil: 'networkidle2' })
  await sleep(1800)
}

async function shot(page, name, fullPage = true) {
  const filePath = path.join(OUTPUT_DIR, name)
  await page.screenshot({ path: filePath, fullPage })
  console.log(`saved ${filePath}`)
}

async function login(page, username, password) {
  await gotoStable(page, `${FRONTEND}/login`)
  const inputs = await page.$$('input')
  if (inputs.length < 2) {
    throw new Error('登录页输入框不足，无法自动登录')
  }
  await page.evaluate(
    ([user, pass]) => {
      const list = Array.from(document.querySelectorAll('input'))
      if (list[0]) {
        list[0].value = user
        list[0].dispatchEvent(new Event('input', { bubbles: true }))
        list[0].dispatchEvent(new Event('change', { bubbles: true }))
      }
      if (list[1]) {
        list[1].value = pass
        list[1].dispatchEvent(new Event('input', { bubbles: true }))
        list[1].dispatchEvent(new Event('change', { bubbles: true }))
      }
    },
    [username, password],
  )
  await page.click('.login-form__submit')
  await page.waitForFunction(() => window.location.pathname !== '/login', { timeout: 15000 })
  await sleep(2200)
}

async function clickFirstByText(page, text) {
  const handles = await page.$$('button, a')
  for (const handle of handles) {
    const value = await page.evaluate((el) => (el.textContent || '').trim(), handle)
    if (value.includes(text)) {
      await handle.click()
      await sleep(2000)
      return true
    }
  }
  return false
}

async function runCustomerShots(browser) {
  const context = await browser.createBrowserContext()
  const page = await context.newPage()
  await page.setViewport({ width: 1440, height: 1600, deviceScaleFactor: 1 })

  await gotoStable(page, `${FRONTEND}/login`)
  await shot(page, '01-login-page.png')

  await login(page, 'user1', '123456')

  await gotoStable(page, `${FRONTEND}/`)
  await shot(page, '02-home-page.png')

  await gotoStable(page, `${FRONTEND}/products`)
  await shot(page, '03-product-list.png')

  await gotoStable(page, `${FRONTEND}/products/1`)
  await shot(page, '04-product-detail.png')

  await gotoStable(page, `${FRONTEND}/shops`)
  await shot(page, '05-shop-list.png')

  await gotoStable(page, `${FRONTEND}/addresses`)
  await shot(page, '06-address-manage.png')

  await gotoStable(page, `${FRONTEND}/orders`)
  await shot(page, '07-order-list.png')

  if (await clickFirstByText(page, '订单详情')) {
    await page.waitForFunction(() => window.location.pathname.startsWith('/orders/'), { timeout: 10000 }).catch(() => {})
    await sleep(2000)
    await shot(page, '08-order-detail.png')
  }

  await page.close()
  await context.close()
}

async function runAdminShots(browser) {
  const context = await browser.createBrowserContext()
  const page = await context.newPage()
  await page.setViewport({ width: 1440, height: 1400, deviceScaleFactor: 1 })

  await login(page, 'admin', '123456')

  await gotoStable(page, `${FRONTEND}/admin/dashboard`)
  await shot(page, '09-admin-dashboard.png')

  await gotoStable(page, `${FRONTEND}/admin/products`)
  await shot(page, '10-admin-products.png')

  await gotoStable(page, `${FRONTEND}/admin/reviews`)
  await shot(page, '11-admin-reviews.png')

  await page.close()
  await context.close()
}

async function main() {
  const browser = await puppeteer.launch({
    executablePath: EDGE_PATH,
    headless: true,
    args: ['--disable-gpu', '--no-sandbox', '--disable-dev-shm-usage'],
  })

  try {
    await runCustomerShots(browser)
    await runAdminShots(browser)
  } finally {
    await browser.close()
  }
}

main().catch((error) => {
  console.error(error)
  process.exit(1)
})
