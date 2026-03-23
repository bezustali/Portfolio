<#-- @ftlvariable name="users" type="ru.itmo.wp.model.domain.User[]" -->
<#import "commons.ftlh" as c>

<@c.page>
    <div class="users datatable">
        <div class="caption">User</div>
        <table>
            <thead>
            <tr>
                <th>Id</th>
                <th>Login</th>
                <#if admin??>
                    <th>Admin</th>
                </#if>
            </tr>
            </thead>
            <tbody>
            <template>
                <tr>
                    <td class="user-id"></td>
                    <td class="user_login"></td>
                    <#if admin??>
                        <td class="user-admin">
                            <span class="admin-value"></span>
                            <button type="button"
                                    class="toggle-admin-btn"
                            >
                            </button>
                        </td>
                    </#if>
                </tr>
            </template>
            <tr class="noData">
                <td colspan="3">
                    No data
                </td>
            </tr>
            </tbody>
        </table>
    </div>

    <script>
        $(function () {
            const $noData = $(".users .noData");
            $noData.find("td").text("Loading...");

            $.ajax({
                dataType: "json",
                type: "POST",
                data: {
                    action: "findAll"
                },
                success: function (response) {
                    response["users"].forEach(function (user) {
                        $noData.hide();
                        const $tr = $($(".users template").prop("content")).clone();
                        $tr.find(".user-id").text(user["id"]);
                        $tr.find(".user_login").text(user["login"]);
                        $tr.find("tr").attr("data-userId", user["id"]);
                        const curIsAdmin = isAdmin(user);
                        $tr.find(".toggle-admin-btn").attr("data-targetId", user["id"]);
                        $tr.find(".toggle-admin-btn").text(curIsAdmin ? "disable" : "enable");
                        $tr.find(".toggle-admin-btn").attr("data-admin", curIsAdmin);
                        $(".users tbody").append($tr);
                    });
                    $(".users tr").click(function () {
                        $.ajax({
                            dataType: "json",
                            data: {
                                action: "findUser",
                                userId: $(this).attr("data-userId")
                            },
                            success: function (response) {
                                notify(response["user"].creationTime);
                            },
                            type: "POST"
                        })
                    });
                    $(".users .toggle-admin-btn").click(function () {
                        if ($(this).data("pending")) {
                            return;
                        }
                        const $btn = $(this);
                        $btn.attr("disabled", true);
                        $btn.data("pending", true);
                        const curIsAdmin = $btn.attr("data-admin") === "true";
                        const action = curIsAdmin ? "removeRole" : "setRole";
                        const targetId = $btn.attr("data-targetId");
                        $.ajax({
                            dataType: "json",
                            type: "POST",
                            data: {
                                action: action,
                                role: "ADMIN",
                                targetId: targetId
                            },
                            success: function (response) {
                                if (response["error"]) {
                                    notifyError("Error: Access denied.");
                                    return;
                                }
                                const newValue = !curIsAdmin;
                                $btn.attr("data-admin", newValue);
                                $btn.text(newValue ? "disable" : "enable");
                                notify("User with id: " + targetId + " is " + (newValue ? "admin" : "default user") + " now.");
                                $btn.data("pending", false);
                                $btn.attr("disabled", false);
                            },
                        })
                    })
                },
            });

            function isAdmin(user) {
                const roles = user.roles;
                return roles.some(role => {
                    const name = role.name;
                    return name === "ADMIN";
                });
            }
        })
    </script>
</@c.page>
