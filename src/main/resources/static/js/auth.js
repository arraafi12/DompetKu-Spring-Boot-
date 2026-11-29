document.addEventListener("DOMContentLoaded", function () {

    const toggleButtons = document.querySelectorAll(".toggle-password");

    toggleButtons.forEach(function (button) {

        button.addEventListener("click", function (event) {

            event.preventDefault();

            const targetId = button.getAttribute("data-target");
            const passwordInput = document.getElementById(targetId);

            if (!passwordInput) {
                console.error("Input password tidak ditemukan:", targetId);
                return;
            }

            // Ubah password menjadi teks atau sebaliknya
            if (passwordInput.type === "password") {
                passwordInput.type = "text";
                button.classList.add("is-visible");
                button.setAttribute("aria-label", "Sembunyikan password");
                button.setAttribute("aria-pressed", "true");
            } else {
                passwordInput.type = "password";
                button.classList.remove("is-visible");
                button.setAttribute("aria-label", "Tampilkan password");
                button.setAttribute("aria-pressed", "false");
            }

        });

    });

});