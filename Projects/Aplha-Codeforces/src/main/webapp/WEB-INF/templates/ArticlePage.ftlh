<#-- @ftlvariable name="users" type="ru.itmo.wp.model.domain.User[]" -->
<link rel="stylesheet" type="text/css" href="css/article.css">
<#import "commons.ftlh" as c>

<@c.page>
    <div class="body">
        <div class="title">New article</div>
        <div class="article topic-edit-form">
            <form method="post" action="">
                <input type="hidden" name="action" value="add"/>
                <table class="table-form vertical-form">
                    <tr>
                        <td class="field-name"><label for="title">Title:</label></td>
                    </tr>
                    <tr>
                        <td><input id="title" name="title"/></td>
                    </tr>
                    <tr>
                        <td class="field-name">
                            <label for="content">Content:</label>
                        </td>
                    </tr>
                    <tr>
                        <td><textarea data-drafts-id="TopicEditFrame" rows="45" id="content" name="content"
                                      class="content "></textarea></td>
                    </tr>
                    <tr>
                        <td><input type="checkbox" id="hidden" name="hidden"/>
                            <label for="hidden">Do not show this article publicly</label></td>
                    </tr>
                </table>
                <div class="error"></div>
                <div class="button-field">
                    <input type="submit" value="Create">
                </div>
            </form>
        </div>
    </div>

    <script>
        $(function () {
            $(".article form").submit(function () {
                const title = $(this).find("input[name='title']").val();
                const content = $(this).find("textarea[name='content']").val();
                const hidden = $(this).find("input[name='hidden']").is(":checked");
                const $error = $(this).find(".error");
                ajax("add", $error, {title: title, content: content, hidden: hidden});

                return false;
            });
        });
    </script>
</@c.page>