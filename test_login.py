from playwright.sync_api import sync_playwright

with sync_playwright() as p:
    browser = p.chromium.launch(headless=False)  # 设置为非无头模式以便查看测试过程
    page = browser.new_page()
    
    # 访问前端登录页面
    page.goto('http://localhost:3000')
    page.wait_for_load_state('networkidle')
    
    # 输入用户名和密码
    page.fill('input[type="text"]', 'admin')
    page.fill('input[type="password"]', '123456')
    
    # 点击登录按钮
    page.click('button[type="submit"]')
    
    # 等待页面跳转，验证登录是否成功
    page.wait_for_load_state('networkidle')
    
    # 检查是否跳转到了系统首页
    current_url = page.url
    print(f"当前URL: {current_url}")
    
    # 检查页面是否包含系统首页的元素
    if page.locator('h1:has-text("Dashboard")').is_visible():
        print("登录成功！")
    else:
        print("登录失败！")
    
    # 截图保存测试结果
    page.screenshot(path='e:\\Desktop\\项目\\caos2\\login_test_result.png', full_page=True)
    
    browser.close()