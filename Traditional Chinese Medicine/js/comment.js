
    document.addEventListener('DOMContentLoaded', function() {
        const commentForm = document.getElementById('comment-form');
        const userEvaluationTable = document.querySelector('.user-evaluation table tbody');

        commentForm.addEventListener('submit', function(event) {
            event.preventDefault(); // 阻止表单默认提交行为

            const name = document.getElementById('comment-name').value;
            const text = document.getElementById('comment-text').value;

            if (name.trim() === '' || text.trim() === '') {
                alert('请输入昵称和评论内容！');
                return;
            }

            // 创建新的用户评价行
            const newRow = document.createElement('tr');
            newRow.innerHTML = `
                <td>${name}</td>
                <td>${text}</td>
            `;

            // 将新行添加到用户评价表格中
            userEvaluationTable.appendChild(newRow);

            // 清空输入框
            document.getElementById('comment-name').value = '';
            document.getElementById('comment-text').value = '';
        });
    });