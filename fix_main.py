import re

file_path = r'D:\GITHUB\hethongquanlykythi\src\main\resources\templates\layout\main.html'

with open(file_path, 'r', encoding='utf-8') as f:
    content = f.read()

# Replace the first instance (under Bàn làm việc)
s1 = r'<a href="#" class="flex items-center gap-space-xs px-space-sm py-space-xs rounded-lg \ntext-on-surface-variant hover:bg-surface-container hover:text-on-surface transition-colors">\n                    <span class="material-symbols-outlined text-\[20px\]">calendar_month</span>\n                    <span class="font-label-md text-label-md">Lịch thi tổng thể</span>\n                </a>'
r1 = r'''<a th:href="@{/admin/ca-thi/all}" class="flex items-center gap-space-xs px-space-sm py-space-xs rounded-lg transition-colors" th:classappend=" ? 'bg-primary-container text-on-primary-container font-semibold' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'">
                    <span class="material-symbols-outlined text-[20px]" th:classappend=" ? 'fill-icon' : ''">calendar_month</span>
                    <span class="font-label-md text-label-md">Lịch thi tổng thể</span>
                </a>'''

# Replace the second instance (under Danh sách kỳ thi) - just remove it entirely.
s2 = r'''<a th:href="@{/admin/ca-thi/all}" class="flex items-center gap-space-xs px-space-sm py-space-xs rounded-lg transition-colors"
                       th:classappend="\$\{activeMenu == 'lich-thi'\} \? 'bg-primary-container text-on-primary-container font-semibold' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'">
                        <span class="material-symbols-outlined text-\[20px\]" th:classappend="\$\{activeMenu == 'lich-thi'\} \? 'fill-icon' : ''">calendar_month</span>
                        <span class="font-label-md text-label-md">Lịch thi tổng thể</span>
                    </a>'''
r2 = ''

s3 = r'''href="javascript:alert\('Tính năng Phân công Giám thị được tích hợp vào từng Ca thi. Vui lòng vào Danh sách Kỳ thi -> Môn thi -> Ca thi để sử dụng.'\)"'''
r3 = r'th:href="@{/admin/phan-cong-giam-thi/all}"'

s4 = r'''href="javascript:alert\('Tính năng Báo cáo \(Tải Excel\) được hiển thị dạng Nút bấm trong Danh sách Kỳ thi và Danh sách Ca thi.'\)"'''
r4 = r'th:href="@{/admin/bao-cao}"'

s5 = r'<span class="font-label-md text-label-md">Tra cứu &amp; In ấn</span>'
r5 = r'<span class="font-label-md text-label-md">Báo cáo &amp; In ấn</span>'

content = re.sub(s1, r1, content, flags=re.MULTILINE)
content = re.sub(s2, r2, content, flags=re.MULTILINE)
content = re.sub(s3, r3, content, flags=re.MULTILINE)
content = re.sub(s4, r4, content, flags=re.MULTILINE)
content = re.sub(s5, r5, content, flags=re.MULTILINE)

with open(file_path, 'w', encoding='utf-8') as f:
    f.write(content)
print("Done")