//轮播器图案、上一个、下一个、图片
document.addEventListener('DOMContentLoaded', function() {
    const container = document.querySelector('.banner-container');
    const prevBtn = document.querySelector('.banner-btn.prev');
    const nextBtn = document.querySelector('.banner-btn.next');
    const images = document.querySelectorAll('.banner img');
    const indicatorsContainer = document.querySelector('.banner-indicators');
    let currentIndex = 0;

    // 创建指示器
    images.forEach((_, index) => {
        const indicator = document.createElement('div');
        indicator.classList.add('indicator');
        if (index === 0) indicator.classList.add('active');
        indicator.addEventListener('click', () => {
            currentIndex = index;
            updateSlide();
        });
        indicatorsContainer.appendChild(indicator);
    });
    function updateSlide() {
        container.style.transform = `translateX(-${currentIndex * 100}%)`;
        // 更新指示器状态
        document.querySelectorAll('.indicator').forEach((indicator, index) => {
            indicator.classList.toggle('active', index === currentIndex);
        });
    }
    prevBtn.addEventListener('click', () => {
        currentIndex = (currentIndex - 1 + images.length) % images.length;
        updateSlide();
    });
    nextBtn.addEventListener('click', () => {
        currentIndex = (currentIndex + 1) % images.length;
        updateSlide();
    });
    // 自动轮播
    setInterval(() => {
        currentIndex = (currentIndex + 1) % images.length;
        updateSlide();
    }, 5000);
});